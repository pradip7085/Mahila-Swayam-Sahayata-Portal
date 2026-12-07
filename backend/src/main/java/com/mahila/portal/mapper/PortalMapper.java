package com.mahila.portal.mapper;

import com.mahila.portal.dto.admin.NotificationDto;
import com.mahila.portal.dto.admin.UserSummaryDto;
import com.mahila.portal.dto.cart.CartDto;
import com.mahila.portal.dto.cart.CartItemDto;
import com.mahila.portal.dto.customer.AddressDto;
import com.mahila.portal.dto.customer.CustomerProfileDto;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.product.CategoryDto;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.product.ReviewDto;
import com.mahila.portal.dto.shg.ShgGroupDto;
import com.mahila.portal.dto.shg.ShgMemberDto;
import com.mahila.portal.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class PortalMapper {

    public CustomerProfileDto toCustomerProfile(User user) {
        CustomerProfileDto dto = new CustomerProfileDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().getName().name());
        dto.setPreferredLanguage(user.getPreferredLanguage());
        dto.setProfileImageUrl(user.getProfileImageUrl());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    public UserSummaryDto toUserSummary(User user) {
        UserSummaryDto dto = new UserSummaryDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().getName().name());
        dto.setActive(user.isActive());
        dto.setPreferredLanguage(user.getPreferredLanguage());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    public AddressDto toAddressDto(Address address) {
        AddressDto dto = new AddressDto();
        dto.setId(address.getId());
        dto.setRecipientName(address.getRecipientName());
        dto.setPhone(address.getPhone());
        dto.setAddressLine1(address.getAddressLine1());
        dto.setAddressLine2(address.getAddressLine2());
        dto.setVillageOrCity(address.getVillageOrCity());
        dto.setTaluka(address.getTaluka());
        dto.setDistrict(address.getDistrict());
        dto.setState(address.getState());
        dto.setPincode(address.getPincode());
        dto.setLandmark(address.getLandmark());
        dto.setDefaultAddress(address.isDefaultAddress());
        dto.setFormattedAddress(address.formatFullAddress());
        return dto;
    }

    public ShgGroupDto toShgGroupDto(ShgGroup shg, long memberCount, long productCount) {
        ShgGroupDto dto = new ShgGroupDto();
        dto.setId(shg.getId());
        dto.setUserId(shg.getUser().getId());
        dto.setGroupName(shg.getGroupName());
        dto.setRegistrationNumber(shg.getRegistrationNumber());
        dto.setVillage(shg.getVillage());
        dto.setTaluka(shg.getTaluka());
        dto.setDistrict(shg.getDistrict());
        dto.setState(shg.getState());
        dto.setPincode(shg.getPincode());
        dto.setContactPerson(shg.getContactPerson());
        dto.setMobileNumber(shg.getMobileNumber());
        dto.setEmail(shg.getEmail());
        dto.setDescription(shg.getDescription());
        dto.setLogoUrl(shg.getLogoUrl());
        dto.setDocumentUrl(shg.getDocumentUrl());
        dto.setVerificationStatus(shg.getVerificationStatus());
        dto.setRejectionReason(shg.getRejectionReason());
        dto.setVerifiedAt(shg.getVerifiedAt());
        dto.setMemberCount(memberCount);
        dto.setProductCount(productCount);
        dto.setCreatedAt(shg.getCreatedAt());
        return dto;
    }

    public ShgMemberDto toShgMemberDto(ShgMember member) {
        ShgMemberDto dto = new ShgMemberDto();
        dto.setId(member.getId());
        dto.setShgGroupId(member.getShgGroup().getId());
        dto.setFullName(member.getFullName());
        dto.setRoleInGroup(member.getRoleInGroup());
        dto.setPhone(member.getPhone());
        dto.setAge(member.getAge());
        dto.setAadhaarLastFour(member.getAadhaarLastFour());
        dto.setSkillArea(member.getSkillArea());
        dto.setActive(member.isActive());
        dto.setJoinedDate(member.getJoinedDate());
        return dto;
    }

    public CategoryDto toCategoryDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setNameEn(category.getNameEn());
        dto.setNameMr(category.getNameMr());
        dto.setSlug(category.getSlug());
        dto.setDescription(category.getDescription());
        dto.setIconName(category.getIconName());
        dto.setActive(category.isActive());
        return dto;
    }

    public ProductDto toProductDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setShgGroupId(product.getShgGroup().getId());
        dto.setShgGroupName(product.getShgGroup().getGroupName());
        dto.setShgDistrict(product.getShgGroup().getDistrict());
        dto.setShgVillage(product.getShgGroup().getVillage());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryNameEn(product.getCategory().getNameEn());
        dto.setCategoryNameMr(product.getCategory().getNameMr());
        dto.setName(product.getName());
        dto.setNameMr(product.getNameMr());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setDiscountPrice(product.getDiscountPrice());
        dto.setEffectivePrice(product.getEffectivePrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setUnit(product.getUnit());
        dto.setApprovalStatus(product.getApprovalStatus());
        dto.setRejectionReason(product.getRejectionReason());
        dto.setActive(product.isActive());
        dto.setFeatured(product.isFeatured());
        dto.setAverageRating(product.getAverageRating());
        dto.setReviewCount(product.getReviewCount());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setImages(product.getImages().stream()
                .map(img -> new ProductDto.ProductImageDto(img.getId(), img.getImageUrl(), img.isPrimaryImage(), img.getSortOrder()))
                .toList());
        return dto;
    }

    public ReviewDto toReviewDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setProductId(review.getProduct().getId());
        dto.setUserId(review.getUser().getId());
        dto.setReviewerName(review.getUser().getFullName());
        dto.setRating(review.getRating());
        dto.setTitle(review.getTitle());
        dto.setComment(review.getComment());
        dto.setVerifiedPurchase(review.isVerifiedPurchase());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }

    public CartDto toCartDto(Cart cart, BigDecimal freeThreshold, BigDecimal standardDelivery) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());
        List<CartItemDto> items = cart.getItems().stream().map(item -> {
            Product p = item.getProduct();
            BigDecimal unitPrice = p.getEffectivePrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            CartItemDto itemDto = new CartItemDto();
            itemDto.setId(item.getId());
            itemDto.setProductId(p.getId());
            itemDto.setProductName(p.getName());
            itemDto.setProductNameMr(p.getNameMr());
            itemDto.setImageUrl(p.getImages().isEmpty() ? null : p.getImages().get(0).getImageUrl());
            itemDto.setShgGroupName(p.getShgGroup().getGroupName());
            itemDto.setUnitPrice(unitPrice);
            itemDto.setQuantity(item.getQuantity());
            itemDto.setAvailableStock(p.getStockQuantity());
            itemDto.setLineTotal(lineTotal);
            return itemDto;
        }).toList();

        BigDecimal subtotal = items.stream()
                .map(CartItemDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal delivery = items.isEmpty() || subtotal.compareTo(freeThreshold) >= 0
                ? BigDecimal.ZERO
                : standardDelivery;

        dto.setItems(items);
        dto.setTotalItems(items.stream().mapToInt(CartItemDto::getQuantity).sum());
        dto.setSubtotal(subtotal);
        dto.setEstimatedDeliveryCharge(delivery);
        dto.setEstimatedTotal(subtotal.add(delivery));
        return dto;
    }

    public OrderDto toOrderDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerId(order.getCustomer().getId());
        dto.setCustomerName(order.getCustomer().getFullName());
        dto.setShippingRecipientName(order.getShippingRecipientName());
        dto.setShippingPhone(order.getShippingPhone());
        dto.setShippingFullAddress(order.getShippingFullAddress());
        dto.setSubtotalAmount(order.getSubtotalAmount());
        dto.setDeliveryCharge(order.getDeliveryCharge());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setCancellationReason(order.getCancellationReason());
        dto.setNotes(order.getNotes());
        dto.setPlacedAt(order.getPlacedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        if (order.getPayment() != null) {
            Payment p = order.getPayment();
            OrderDto.PaymentDto pd = new OrderDto.PaymentDto();
            pd.setId(p.getId());
            pd.setPaymentMethod(p.getPaymentMethod());
            pd.setProvider(p.getProvider());
            pd.setTransactionReference(p.getTransactionReference());
            pd.setGatewayOrderId(p.getGatewayOrderId());
            pd.setAmount(p.getAmount());
            pd.setPaymentStatus(p.getPaymentStatus());
            pd.setPaymentDate(p.getPaymentDate());
            dto.setPayment(pd);
        }

        dto.setItems(order.getItems().stream().map(oi -> {
            OrderDto.OrderItemDto idto = new OrderDto.OrderItemDto();
            idto.setId(oi.getId());
            idto.setProductId(oi.getProduct().getId());
            idto.setShgGroupId(oi.getShgGroup().getId());
            idto.setShgGroupName(oi.getShgGroup().getGroupName());
            idto.setProductName(oi.getProductName());
            if (!oi.getProduct().getImages().isEmpty()) {
                idto.setImageUrl(oi.getProduct().getImages().get(0).getImageUrl());
            }
            idto.setQuantity(oi.getQuantity());
            idto.setUnitPrice(oi.getUnitPrice());
            idto.setLineTotal(oi.getLineTotal());
            idto.setItemStatus(oi.getItemStatus());
            return idto;
        }).toList());

        return dto;
    }

    public NotificationDto toNotificationDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setRead(notification.isRead());
        dto.setReferenceId(notification.getReferenceId());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}
