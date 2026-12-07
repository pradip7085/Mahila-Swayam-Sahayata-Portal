package com.mahila.portal.service.impl;

import com.mahila.portal.dto.product.*;
import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.ProductApprovalStatus;
import com.mahila.portal.entity.enums.RoleName;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ForbiddenException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.*;
import com.mahila.portal.service.NotificationService;
import com.mahila.portal.service.ProductService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ShgGroupRepository shgGroupRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final NotificationService notificationService;
    private final PortalMapper mapper;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ShgGroupRepository shgGroupRepository,
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            OrderItemRepository orderItemRepository,
            NotificationService notificationService,
            PortalMapper mapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.shgGroupRepository = shgGroupRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> browsePublicProducts(String search, Long categoryId, Long shgId,
                                                   BigDecimal minPrice, BigDecimal maxPrice,
                                                   String sortBy, int page, int size) {
        Sort sort = switch (sortBy != null ? sortBy : "newest") {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "rating" -> Sort.by(Sort.Direction.DESC, "averageRating");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50), sort);

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("approvalStatus"), ProductApprovalStatus.APPROVED));
            predicates.add(cb.isTrue(root.get("active")));
            predicates.add(cb.equal(root.get("shgGroup").get("verificationStatus"), ShgVerificationStatus.VERIFIED));

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("nameMr"), "")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (shgId != null) {
                predicates.add(cb.equal(root.get("shgGroup").get("id"), shgId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec, pageable).map(mapper::toProductDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getPublicProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (product.getApprovalStatus() != ProductApprovalStatus.APPROVED || !product.isActive()
                || product.getShgGroup().getVerificationStatus() != ShgVerificationStatus.VERIFIED) {
            throw new ResourceNotFoundException("Product is not currently available.");
        }
        return mapper.toProductDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getShgProducts(Long userId) {
        ShgGroup shg = findShgByUserId(userId);
        return productRepository.findByShgGroupIdOrderByCreatedAtDesc(shg.getId())
                .stream()
                .map(mapper::toProductDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductDto createProduct(Long userId, ProductRequest request) {
        ShgGroup shg = findShgByUserId(userId);
        ensureShgVerified(shg);
        validatePricing(request.getPrice(), request.getDiscountPrice());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        Product product = new Product();
        product.setShgGroup(shg);
        product.setCategory(category);
        applyProductFields(product, request);
        product.setApprovalStatus(ProductApprovalStatus.PENDING);

        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            replaceImages(product, request.getImageUrls());
        }

        final Product saved = productRepository.save(product);
        userRepository.findByRoleNameOrderByCreatedAtDesc(RoleName.ADMIN)
                .forEach(admin -> notificationService.createNotification(
                        admin,
                        "New Product Pending Approval",
                        shg.getGroupName() + " submitted '" + saved.getName() + "' for review.",
                        "PRODUCT_APPROVAL",
                        saved.getId()
                ));

        return mapper.toProductDto(saved);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long userId, Long productId, ProductRequest request) {
        ShgGroup shg = findShgByUserId(userId);
        ensureShgVerified(shg);
        validatePricing(request.getPrice(), request.getDiscountPrice());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!product.getShgGroup().getId().equals(shg.getId())) {
            throw new ForbiddenException("You can only modify your own group's products.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        product.setCategory(category);
        applyProductFields(product, request);
        if (product.getApprovalStatus() == ProductApprovalStatus.REJECTED) {
            product.setApprovalStatus(ProductApprovalStatus.PENDING);
            product.setRejectionReason(null);
        }
        if (request.getImageUrls() != null) {
            replaceImages(product, request.getImageUrls());
        }

        return mapper.toProductDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long userId, Long productId) {
        ShgGroup shg = findShgByUserId(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!product.getShgGroup().getId().equals(shg.getId())) {
            throw new ForbiddenException("You can only delete your own group's products.");
        }
        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductDto attachImages(Long userId, Long productId, List<String> imageUrls) {
        ShgGroup shg = findShgByUserId(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!product.getShgGroup().getId().equals(shg.getId())) {
            throw new ForbiddenException("You can only update images for your own products.");
        }
        int order = product.getImages().size() + 1;
        boolean hasPrimary = product.getImages().stream().anyMatch(ProductImage::isPrimaryImage);
        for (String url : imageUrls) {
            if (url != null && !url.isBlank()) {
                ProductImage img = new ProductImage();
                img.setProduct(product);
                img.setImageUrl(url.trim());
                img.setPrimaryImage(!hasPrimary);
                img.setSortOrder(order++);
                product.getImages().add(img);
                hasPrimary = true;
            }
        }
        return mapper.toProductDto(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(mapper::toCategoryDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getProductReviews(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(mapper::toReviewDto)
                .toList();
    }

    @Override
    @Transactional
    public ReviewDto addOrUpdateReview(Long userId, Long productId, ReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Review review = reviewRepository.findByProductIdAndUserId(productId, userId)
                .orElseGet(() -> {
                    Review r = new Review();
                    r.setProduct(product);
                    r.setUser(user);
                    return r;
                });

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setComment(request.getComment());
        review.setVerifiedPurchase(orderItemRepository.hasCustomerPurchasedProduct(userId, productId));
        review = reviewRepository.save(review);

        List<Review> allReviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        double avg = allReviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        product.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount(allReviews.size());
        productRepository.save(product);

        return mapper.toReviewDto(review);
    }

    private ShgGroup findShgByUserId(Long userId) {
        return shgGroupRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG profile not found."));
    }

    private void ensureShgVerified(ShgGroup shg) {
        if (shg.getVerificationStatus() != ShgVerificationStatus.VERIFIED) {
            throw new ForbiddenException("Only verified SHGs can add or sell products. Current status: " + shg.getVerificationStatus());
        }
    }

    private void validatePricing(BigDecimal price, BigDecimal discountPrice) {
        if (discountPrice != null && discountPrice.compareTo(price) >= 0) {
            throw new BadRequestException("Discount price must be strictly less than regular price.");
        }
    }

    private void applyProductFields(Product product, ProductRequest request) {
        product.setName(request.getName().trim());
        product.setNameMr(request.getNameMr() != null ? request.getNameMr().trim() : null);
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setDiscountPrice(request.getDiscountPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setUnit(request.getUnit().trim());
        product.setActive(request.isActive());
    }

    private void replaceImages(Product product, List<String> urls) {
        product.getImages().clear();
        int idx = 1;
        for (String url : urls) {
            if (url != null && !url.isBlank()) {
                ProductImage img = new ProductImage();
                img.setProduct(product);
                img.setImageUrl(url.trim());
                img.setPrimaryImage(idx == 1);
                img.setSortOrder(idx++);
                product.getImages().add(img);
            }
        }
    }
}
