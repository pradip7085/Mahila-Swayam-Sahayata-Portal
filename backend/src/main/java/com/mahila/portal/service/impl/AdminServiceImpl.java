package com.mahila.portal.service.impl;

import com.mahila.portal.dto.admin.AdminDashboardDto;
import com.mahila.portal.dto.admin.UserSummaryDto;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.product.CategoryDto;
import com.mahila.portal.dto.product.CategoryRequest;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.shg.ShgGroupDto;
import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.*;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.*;
import com.mahila.portal.service.AdminService;
import com.mahila.portal.service.NotificationService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ShgGroupRepository shgGroupRepository;
    private final ShgMemberRepository shgMemberRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService notificationService;
    private final PortalMapper mapper;

    public AdminServiceImpl(
            UserRepository userRepository,
            ShgGroupRepository shgGroupRepository,
            ShgMemberRepository shgMemberRepository,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            NotificationService notificationService,
            PortalMapper mapper) {
        this.userRepository = userRepository;
        this.shgGroupRepository = shgGroupRepository;
        this.shgMemberRepository = shgMemberRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardStats() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalCustomers(userRepository.countByRoleName(RoleName.CUSTOMER));
        dto.setTotalShgs(shgGroupRepository.count());
        dto.setPendingShgApprovals(shgGroupRepository.countByVerificationStatus(ShgVerificationStatus.PENDING));
        dto.setVerifiedShgs(shgGroupRepository.countByVerificationStatus(ShgVerificationStatus.VERIFIED));
        dto.setTotalProducts(productRepository.count());
        dto.setPendingProductApprovals(productRepository.countByApprovalStatus(ProductApprovalStatus.PENDING));
        dto.setTotalOrders(orderRepository.count());
        dto.setDeliveredOrders(orderRepository.countByStatus(OrderStatus.DELIVERED));

        BigDecimal totalSales = orderRepository.sumTotalRevenueExcludingStatus(OrderStatus.CANCELLED);
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        BigDecimal monthlyRevenue = orderRepository.sumRevenueSinceExcludingStatus(OrderStatus.CANCELLED, startOfMonth);

        dto.setTotalSales(totalSales != null ? totalSales : BigDecimal.ZERO);
        dto.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(mapper::toUserSummary)
                .toList();
    }

    @Override
    @Transactional
    public UserSummaryDto toggleUserActive(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (user.getRole().getName() == RoleName.ADMIN && !active) {
            throw new BadRequestException("Admin accounts cannot be deactivated.");
        }
        user.setActive(active);
        return mapper.toUserSummary(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShgGroupDto> getAllShgs(String statusFilter) {
        List<ShgGroup> list;
        if (statusFilter != null && !statusFilter.isBlank()) {
            ShgVerificationStatus status = ShgVerificationStatus.valueOf(statusFilter.trim().toUpperCase());
            list = shgGroupRepository.findByVerificationStatusOrderByCreatedAtDesc(status);
        } else {
            list = shgGroupRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream()
                .map(g -> mapper.toShgGroupDto(
                        g,
                        shgMemberRepository.countByShgGroupIdAndActiveTrue(g.getId()),
                        productRepository.countByShgGroupId(g.getId())))
                .toList();
    }

    @Override
    @Transactional
    public ShgGroupDto approveShg(Long shgId) {
        ShgGroup shg = shgGroupRepository.findById(shgId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG not found."));
        shg.setVerificationStatus(ShgVerificationStatus.VERIFIED);
        shg.setRejectionReason(null);
        shg.setVerifiedAt(LocalDateTime.now());
        shg = shgGroupRepository.save(shg);

        notificationService.createNotification(
                shg.getUser(),
                "SHG Verified!",
                "Congratulations! " + shg.getGroupName() + " has been verified. You can now add and sell products.",
                "SHG_APPROVAL",
                shg.getId()
        );

        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional
    public ShgGroupDto rejectShg(Long shgId, String reason) {
        ShgGroup shg = shgGroupRepository.findById(shgId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG not found."));
        shg.setVerificationStatus(ShgVerificationStatus.REJECTED);
        shg.setRejectionReason(reason.trim());
        shg = shgGroupRepository.save(shg);

        notificationService.createNotification(
                shg.getUser(),
                "SHG Verification Rejected",
                "Your SHG registration was rejected: " + reason,
                "SHG_APPROVAL",
                shg.getId()
        );

        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional
    public ShgGroupDto suspendShg(Long shgId, String reason) {
        ShgGroup shg = shgGroupRepository.findById(shgId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG not found."));
        shg.setVerificationStatus(ShgVerificationStatus.SUSPENDED);
        shg.setRejectionReason(reason != null && !reason.isBlank() ? reason.trim() : "Suspended by administrator");
        shg = shgGroupRepository.save(shg);

        notificationService.createNotification(
                shg.getUser(),
                "SHG Account Suspended",
                "Your SHG account has been suspended. Reason: " + shg.getRejectionReason(),
                "SHG_STATUS",
                shg.getId()
        );

        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts(String statusFilter) {
        List<Product> list;
        if (statusFilter != null && !statusFilter.isBlank()) {
            ProductApprovalStatus status = ProductApprovalStatus.valueOf(statusFilter.trim().toUpperCase());
            list = productRepository.findByApprovalStatusOrderByCreatedAtDesc(status);
        } else {
            list = productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        return list.stream().map(mapper::toProductDto).toList();
    }

    @Override
    @Transactional
    public ProductDto approveProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        product.setApprovalStatus(ProductApprovalStatus.APPROVED);
        product.setRejectionReason(null);
        product = productRepository.save(product);

        notificationService.createNotification(
                product.getShgGroup().getUser(),
                "Product Approved",
                "Your product '" + product.getName() + "' is now live on the marketplace.",
                "PRODUCT_APPROVAL",
                product.getId()
        );
        return mapper.toProductDto(product);
    }

    @Override
    @Transactional
    public ProductDto rejectProduct(Long productId, String reason) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        product.setApprovalStatus(ProductApprovalStatus.REJECTED);
        product.setRejectionReason(reason.trim());
        product = productRepository.save(product);

        notificationService.createNotification(
                product.getShgGroup().getUser(),
                "Product Rejected",
                "Your product '" + product.getName() + "' was rejected: " + reason,
                "PRODUCT_APPROVAL",
                product.getId()
        );
        return mapper.toProductDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(mapper::toCategoryDto)
                .toList();
    }

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameEnIgnoreCase(request.getNameEn().trim())) {
            throw new BadRequestException("Category already exists.");
        }
        String slug = request.getNameEn().trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
        if (categoryRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Category category = new Category();
        category.setNameEn(request.getNameEn().trim());
        category.setNameMr(request.getNameMr().trim());
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category.setIconName(request.getIconName());
        category.setActive(request.isActive());
        return mapper.toCategoryDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryDto updateCategory(Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        category.setNameEn(request.getNameEn().trim());
        category.setNameMr(request.getNameMr().trim());
        category.setDescription(request.getDescription());
        category.setIconName(request.getIconName());
        category.setActive(request.isActive());
        return mapper.toCategoryDto(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAllByOrderByPlacedAtDesc()
                .stream()
                .map(mapper::toOrderDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto.PaymentDto> getAllTransactions() {
        return paymentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(p -> {
                    OrderDto.PaymentDto pd = new OrderDto.PaymentDto();
                    pd.setId(p.getId());
                    pd.setPaymentMethod(p.getPaymentMethod());
                    pd.setProvider(p.getProvider());
                    pd.setTransactionReference(p.getTransactionReference());
                    pd.setGatewayOrderId(p.getGatewayOrderId());
                    pd.setAmount(p.getAmount());
                    pd.setPaymentStatus(p.getPaymentStatus());
                    pd.setPaymentDate(p.getPaymentDate());
                    return pd;
                })
                .toList();
    }
}
