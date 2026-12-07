package com.mahila.portal.dto.admin;

import jakarta.validation.constraints.NotBlank;

public class RejectionReasonRequest {
    @NotBlank(message = "Reason is required when rejecting")
    private String reason;

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
