package com.mahila.portal.dto.admin;

import java.math.BigDecimal;

public class AdminDashboardDto {
    private long totalUsers;
    private long totalCustomers;
    private long totalShgs;
    private long pendingShgApprovals;
    private long verifiedShgs;
    private long totalProducts;
    private long pendingProductApprovals;
    private long totalOrders;
    private long deliveredOrders;
    private BigDecimal totalSales;
    private BigDecimal monthlyRevenue;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }
    public long getTotalShgs() { return totalShgs; }
    public void setTotalShgs(long totalShgs) { this.totalShgs = totalShgs; }
    public long getPendingShgApprovals() { return pendingShgApprovals; }
    public void setPendingShgApprovals(long pendingShgApprovals) { this.pendingShgApprovals = pendingShgApprovals; }
    public long getVerifiedShgs() { return verifiedShgs; }
    public void setVerifiedShgs(long verifiedShgs) { this.verifiedShgs = verifiedShgs; }
    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
    public long getPendingProductApprovals() { return pendingProductApprovals; }
    public void setPendingProductApprovals(long pendingProductApprovals) { this.pendingProductApprovals = pendingProductApprovals; }
    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }
    public long getDeliveredOrders() { return deliveredOrders; }
    public void setDeliveredOrders(long deliveredOrders) { this.deliveredOrders = deliveredOrders; }
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
}
