package com.mahila.portal.service;

import com.mahila.portal.dto.auth.*;

public interface AuthService {
    AuthResponse registerCustomer(RegisterCustomerRequest request);
    AuthResponse registerShg(RegisterShgRequest request);
    AuthResponse login(LoginRequest request);
    String initiateForgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
