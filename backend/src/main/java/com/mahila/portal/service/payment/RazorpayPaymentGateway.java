package com.mahila.portal.service.payment;

import com.mahila.portal.entity.Order;
import com.mahila.portal.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
public class RazorpayPaymentGateway implements PaymentGateway {

    private final String keyId;
    private final String keySecret;

    public RazorpayPaymentGateway(
            @Value("${app.payment.razorpay.key-id:}") String keyId,
            @Value("${app.payment.razorpay.key-secret:}") String keySecret) {
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    @Override
    public String getProviderName() {
        return "RAZORPAY";
    }

    @Override
    public boolean isConfigured() {
        return StringUtils.hasText(keyId) && StringUtils.hasText(keySecret)
                && !keyId.contains("your_key_id") && !keySecret.contains("your_razorpay");
    }

    @Override
    public String createGatewayOrder(Order order) {
        if (!isConfigured()) {
            throw new BadRequestException(
                    "Online payment gateway (Razorpay) credentials are not configured. " +
                    "Please configure RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET or select Cash on Delivery.");
        }
        // Integration hook: call Razorpay Orders API (https://api.razorpay.com/v1/orders)
        // with amount in paise = order.getTotalAmount().multiply(100).longValue()
        // and receipt = order.getOrderNumber().
        throw new BadRequestException(
                "Razorpay live order creation requires active Razorpay API client configuration.");
    }

    @Override
    public boolean verifySignature(String gatewayOrderId, String gatewayPaymentId, String signature) {
        if (!isConfigured()) {
            throw new BadRequestException("Razorpay secret is not configured; cannot verify payment signature.");
        }
        if (!StringUtils.hasText(gatewayOrderId) || !StringUtils.hasText(gatewayPaymentId) || !StringUtils.hasText(signature)) {
            return false;
        }
        try {
            String payload = gatewayOrderId + "|" + gatewayPaymentId;
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hash = sha256Hmac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedSignature = HexFormat.of().formatHex(hash);
            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ex) {
            return false;
        }
    }
}
