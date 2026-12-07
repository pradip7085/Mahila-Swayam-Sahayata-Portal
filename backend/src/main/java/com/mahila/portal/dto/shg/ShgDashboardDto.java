package com.mahila.portal.dto.shg;

import com.mahila.portal.entity.enums.ShgVerificationStatus;
import java.math.BigDecimal;
import java.util.List;

public class ShgDashboardDto {
    private Long shgGroupId;
    private String groupName;
    private ShgVerificationStatus verificationStatus;
    private String rejectionReason;
    private long totalMembers;
    private long totalProducts;
    private long approvedProducts;
    private long pendingProducts;
    private long totalOrders;
    private BigDecimal totalRevenue;
    private BigDecimal monthlyRevenue;
    private List<BestSellingProductDto> bestSellingProducts;

    public static class BestSellingProductDto {
        private Long productId;
        private String productName;
        private long unitsSold;
        private BigDecimal revenue;

        public BestSellingProductDto() {}

        public BestSellingProductDto(Long productId, String productName, long unitsSold, BigDecimal revenue) {
            this.productId = productId;
            this.productName = productName;
            this.unitsSold = unitsSold;
            this.revenue = revenue;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public long getUnitsSold() { return unitsSold; }
        public void setUnitsSold(long unitsSold) { this.unitsSold = unitsSold; }
        public BigDecimal getRevenue() { return revenue; }
        public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    }

    public Long getShgGroupId() { return shgGroupId; }
    public void setShgGroupId(Long shgGroupId) { this.shgGroupId = shgGroupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public ShgVerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(ShgVerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public long getTotalMembers() { return totalMembers; }
    public void setTotalMembers(long totalMembers) { this.totalMembers = totalMembers; }
    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
    public long getApprovedProducts() { return approvedProducts; }
    public void setApprovedProducts(long approvedProducts) { this.approvedProducts = approvedProducts; }
    public long getPendingProducts() { return pendingProducts; }
    public void setPendingProducts(long pendingProducts) { this.pendingProducts = pendingProducts; }
    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
    public List<BestSellingProductDto> getBestSellingProducts() { return bestSellingProducts; }
    public void setBestSellingProducts(List<BestSellingProductDto> bestSellingProducts) { this.bestSellingProducts = bestSellingProducts; }
}
