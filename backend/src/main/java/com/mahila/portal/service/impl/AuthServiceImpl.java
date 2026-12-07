package com.mahila.portal.service.impl;

import com.mahila.portal.dto.auth.*;
import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.RoleName;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.repository.*;
import com.mahila.portal.security.CustomUserDetails;
import com.mahila.portal.security.JwtTokenProvider;
import com.mahila.portal.service.AuthService;
import com.mahila.portal.service.NotificationService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ShgGroupRepository shgGroupRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final NotificationService notificationService;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            ShgGroupRepository shgGroupRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.shgGroupRepository = shgGroupRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public AuthResponse registerCustomer(RegisterCustomerRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("CUSTOMER role not configured."));

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.getPhone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(customerRole);
        user.setActive(true);
        user.setPreferredLanguage(normalizeLang(request.getPreferredLanguage()));
        user = userRepository.save(user);

        CustomUserDetails details = new CustomUserDetails(user);
        String token = jwtTokenProvider.generateToken(details);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(),
                user.getPhone(), RoleName.CUSTOMER.name(), user.getPreferredLanguage(), null);
    }

    @Override
    @Transactional
    public AuthResponse registerShg(RegisterShgRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }
        if (request.getRegistrationNumber() != null && !request.getRegistrationNumber().isBlank()
                && shgGroupRepository.existsByRegistrationNumber(request.getRegistrationNumber().trim())) {
            throw new BadRequestException("This SHG registration number is already registered.");
        }

        Role shgRole = roleRepository.findByName(RoleName.SHG)
                .orElseThrow(() -> new ResourceNotFoundException("SHG role not configured."));

        User user = new User();
        user.setFullName(request.getContactPerson().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.getMobileNumber().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(shgRole);
        user.setActive(true);
        user.setPreferredLanguage(normalizeLang(request.getPreferredLanguage()));
        user = userRepository.save(user);

        ShgGroup shg = new ShgGroup();
        shg.setUser(user);
        shg.setGroupName(request.getGroupName().trim());
        shg.setRegistrationNumber(
                request.getRegistrationNumber() != null && !request.getRegistrationNumber().isBlank()
                        ? request.getRegistrationNumber().trim()
                        : null);
        shg.setVillage(request.getVillage().trim());
        shg.setTaluka(request.getTaluka().trim());
        shg.setDistrict(request.getDistrict().trim());
        shg.setState(request.getState() != null && !request.getState().isBlank() ? request.getState().trim() : "Maharashtra");
        shg.setPincode(request.getPincode().trim());
        shg.setContactPerson(request.getContactPerson().trim());
        shg.setMobileNumber(request.getMobileNumber().trim());
        shg.setEmail(normalizedEmail);
        shg.setDescription(request.getDescription());
        shg.setLogoUrl(request.getLogoUrl());
        shg.setDocumentUrl(request.getDocumentUrl());
        shg.setVerificationStatus(ShgVerificationStatus.PENDING);
        shg = shgGroupRepository.save(shg);

        final ShgGroup savedShg = shg;
        userRepository.findByRoleNameOrderByCreatedAtDesc(RoleName.ADMIN)
                .forEach(admin -> notificationService.createNotification(
                        admin,
                        "New SHG Registration",
                        savedShg.getGroupName() + " (" + savedShg.getDistrict() + ") has registered and awaits verification.",
                        "SHG_APPROVAL",
                        savedShg.getId()
                ));

        CustomUserDetails details = new CustomUserDetails(user);
        String token = jwtTokenProvider.generateToken(details);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(),
                user.getPhone(), RoleName.SHG.name(), user.getPreferredLanguage(),
                shg.getVerificationStatus().name());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword()));

        CustomUserDetails details = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(details.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String shgStatus = null;
        if (user.getRole().getName() == RoleName.SHG) {
            shgStatus = shgGroupRepository.findByUserId(user.getId())
                    .map(g -> g.getVerificationStatus().name())
                    .orElse(null);
        }

        String token = jwtTokenProvider.generateToken(details);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(),
                user.getPhone(), user.getRole().getName().name(), user.getPreferredLanguage(), shgStatus);
    }

    @Override
    @Transactional
    public String initiateForgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("No account found with that email address."));

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(UUID.randomUUID().toString());
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        resetToken.setUsed(false);
        resetTokenRepository.save(resetToken);

        return resetToken.getToken();
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = resetTokenRepository.findByToken(request.getToken().trim())
                .orElseThrow(() -> new BadRequestException("Invalid password reset token."));

        if (resetToken.isUsed() || resetToken.isExpired()) {
            throw new BadRequestException("Password reset token has expired or already been used.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);
    }

    private String normalizeLang(String lang) {
        return "mr".equalsIgnoreCase(lang) ? "mr" : "en";
    }
}
