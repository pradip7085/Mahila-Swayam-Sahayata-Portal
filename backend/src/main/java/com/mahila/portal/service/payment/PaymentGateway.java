package com.mahila.portal.service.payment;

import com.mahila.portal.entity.Order;

public interface PaymentGateway {
    String getProviderName();
    boolean isConfigured();
    String createGatewayOrder(Order order);
    boolean verifySignature(String gatewayOrderId, String gatewayPaymentId, String signature);
}
