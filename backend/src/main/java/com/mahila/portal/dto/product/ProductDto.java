package com.mahila.portal.dto.product;

import com.mahila.portal.entity.enums.ProductApprovalStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDto {
    private Long id;
    private Long shgGroupId;
    private String shgGroupName;
    private String shgDistrict;
    private String shgVillage;
    private Long categoryId;
    private String categoryNameEn;
    private String categoryNameMr;
    private String name;
    private String nameMr;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private BigDecimal effectivePrice;
    private Integer stockQuantity;
    private String unit;
    private ProductApprovalStatus approvalStatus;
    private String rejectionReason;
    private boolean active;
    private boolean featured;
    private BigDecimal averageRating;
    private Integer reviewCount;
    private List<ProductImageDto> images;
    private LocalDateTime createdAt;

    public static class ProductImageDto {
        private Long id;
        private String imageUrl;
        private boolean primaryImage;
        private Integer sortOrder;

        public ProductImageDto() {}
        public ProductImageDto(Long id, String imageUrl, boolean primaryImage, Integer sortOrder) {
            this.id = id;
            this.imageUrl = imageUrl;
            this.primaryImage = primaryImage;
            this.sortOrder = sortOrder;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public boolean isPrimaryImage() { return primaryImage; }
        public void setPrimaryImage(boolean primaryImage) { this.primaryImage = primaryImage; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getShgGroupId() { return shgGroupId; }
    public void setShgGroupId(Long shgGroupId) { this.shgGroupId = shgGroupId; }
    public String getShgGroupName() { return shgGroupName; }
    public void setShgGroupName(String shgGroupName) { this.shgGroupName = shgGroupName; }
    public String getShgDistrict() { return shgDistrict; }
    public void setShgDistrict(String shgDistrict) { this.shgDistrict = shgDistrict; }
    public String getShgVillage() { return shgVillage; }
    public void setShgVillage(String shgVillage) { this.shgVillage = shgVillage; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryNameEn() { return categoryNameEn; }
    public void setCategoryNameEn(String categoryNameEn) { this.categoryNameEn = categoryNameEn; }
    public String getCategoryNameMr() { return categoryNameMr; }
    public void setCategoryNameMr(String categoryNameMr) { this.categoryNameMr = categoryNameMr; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameMr() { return nameMr; }
    public void setNameMr(String nameMr) { this.nameMr = nameMr; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getDiscountPrice() { return discountPrice; }
    public void setDiscountPrice(BigDecimal discountPrice) { this.discountPrice = discountPrice; }
    public BigDecimal getEffectivePrice() { return effectivePrice; }
    public void setEffectivePrice(BigDecimal effectivePrice) { this.effectivePrice = effectivePrice; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public ProductApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ProductApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public BigDecimal getAverageRating() { return averageRating; }
    public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public List<ProductImageDto> getImages() { return images; }
    public void setImages(List<ProductImageDto> images) { this.images = images; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
