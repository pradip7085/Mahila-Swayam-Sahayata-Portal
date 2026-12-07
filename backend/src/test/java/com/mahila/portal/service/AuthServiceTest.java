package com.mahila.portal.service;

import com.mahila.portal.dto.auth.*;
import com.mahila.portal.entity.PasswordResetToken;
import com.mahila.portal.entity.Role;
import com.mahila.portal.entity.ShgGroup;
import com.mahila.portal.entity.User;
import com.mahila.portal.entity.enums.RoleName;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.repository.*;
import com.mahila.portal.security.CustomUserDetails;
import com.mahila.portal.security.JwtTokenProvider;
import com.mahila.portal.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private ShgGroupRepository shgGroupRepository;
    @Mock private PasswordResetTokenRepository resetTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private AuthServiceImpl authService;

    private Role customerRole;
    private Role shgRole;

    @BeforeEach
    void setUp() {
        customerRole = new Role(RoleName.CUSTOMER, "Customer");
        customerRole.setId(3L);
        shgRole = new Role(RoleName.SHG, "SHG");
        shgRole.setId(2L);
    }

    @Test
    void registerCustomer_succeeds_andHashesPassword() {
        RegisterCustomerRequest req = new RegisterCustomerRequest();
        req.setFullName("Ananya Joshi");
        req.setEmail("ananya@example.com");
        req.setPhone("9876543210");
        req.setPassword("Secure@123");

        when(userRepository.existsByEmailIgnoreCase("ananya@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.CUSTOMER)).thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode("Secure@123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(jwtTokenProvider.generateToken(any(CustomUserDetails.class))).thenReturn("jwt-token-123");

        AuthResponse response = authService.registerCustomer(req);

        assertEquals("jwt-token-123", response.getToken());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("ananya@example.com", response.getEmail());
        verify(passwordEncoder).encode("Secure@123");
    }

    @Test
    void registerCustomer_duplicateEmail_throwsBadRequest() {
        RegisterCustomerRequest req = new RegisterCustomerRequest();
        req.setFullName("Ananya");
        req.setEmail("dup@example.com");
        req.setPhone("9876543210");
        req.setPassword("Secure@123");

        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.registerCustomer(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerShg_createsPendingShgGroup() {
        RegisterShgRequest req = new RegisterShgRequest();
        req.setGroupName("Lakshmi Bachat Gat");
        req.setVillage("Baramati");
        req.setTaluka("Baramati");
        req.setDistrict("Pune");
        req.setPincode("413102");
        req.setContactPerson("Vaishali Kale");
        req.setMobileNumber("9822112233");
        req.setEmail("lakshmi@shg.in");
        req.setPassword("Secure@123");

        when(userRepository.existsByEmailIgnoreCase("lakshmi@shg.in")).thenReturn(false);
        when(roleRepository.findByName(RoleName.SHG)).thenReturn(Optional.of(shgRole));
        when(passwordEncoder.encode("Secure@123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(20L);
            return u;
        });
        when(shgGroupRepository.save(any(ShgGroup.class))).thenAnswer(inv -> {
            ShgGroup g = inv.getArgument(0);
            g.setId(5L);
            return g;
        });
        when(userRepository.findByRoleNameOrderByCreatedAtDesc(RoleName.ADMIN)).thenReturn(List.of());
        when(jwtTokenProvider.generateToken(any(CustomUserDetails.class))).thenReturn("shg-jwt");

        AuthResponse response = authService.registerShg(req);

        assertEquals("SHG", response.getRole());
        assertEquals(ShgVerificationStatus.PENDING.name(), response.getShgVerificationStatus());
    }

    @Test
    void resetPassword_expiredToken_throwsBadRequest() {
        PasswordResetToken expired = new PasswordResetToken();
        expired.setToken("expired-tok");
        expired.setUsed(false);
        expired.setExpiresAt(LocalDateTime.now().minusMinutes(5));

        when(resetTokenRepository.findByToken("expired-tok")).thenReturn(Optional.of(expired));

        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("expired-tok");
        req.setNewPassword("NewPass@123");

        assertThrows(BadRequestException.class, () -> authService.resetPassword(req));
    }
}
