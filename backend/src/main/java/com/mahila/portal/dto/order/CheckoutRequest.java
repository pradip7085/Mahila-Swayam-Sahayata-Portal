package com.mahila.portal.dto.order;

import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.entity.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class CheckoutRequest {
    private Long addressId;

    @Valid
    private AddressRequest newAddress;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod = PaymentMethod.COD;

    private String notes;

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
    public AddressRequest getNewAddress() { return newAddress; }
    public void setNewAddress(AddressRequest newAddress) { this.newAddress = newAddress; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
