package com.mahila.portal.service.impl;

import com.mahila.portal.dto.shg.*;
import com.mahila.portal.entity.Product;
import com.mahila.portal.entity.ShgGroup;
import com.mahila.portal.entity.ShgMember;
import com.mahila.portal.entity.enums.OrderStatus;
import com.mahila.portal.entity.enums.ProductApprovalStatus;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.*;
import com.mahila.portal.service.ShgService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShgServiceImpl implements ShgService {

    private final ShgGroupRepository shgGroupRepository;
    private final ShgMemberRepository shgMemberRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PortalMapper mapper;

    public ShgServiceImpl(
            ShgGroupRepository shgGroupRepository,
            ShgMemberRepository shgMemberRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PortalMapper mapper) {
        this.shgGroupRepository = shgGroupRepository;
        this.shgMemberRepository = shgMemberRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShgGroupDto> getVerifiedShgDirectory(String district) {
        List<ShgGroup> groups = (district != null && !district.isBlank())
                ? shgGroupRepository.findByVerificationStatusAndDistrictIgnoreCaseOrderByGroupNameAsc(
                        ShgVerificationStatus.VERIFIED, district.trim())
                : shgGroupRepository.findByVerificationStatusOrderByCreatedAtDesc(ShgVerificationStatus.VERIFIED);

        return groups.stream()
                .map(g -> mapper.toShgGroupDto(
                        g,
                        shgMemberRepository.countByShgGroupIdAndActiveTrue(g.getId()),
                        productRepository.countByShgGroupId(g.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ShgGroupDto getPublicShgDetails(Long shgId) {
        ShgGroup shg = shgGroupRepository.findById(shgId)
                .orElseThrow(() -> new ResourceNotFoundException("Self-Help Group not found."));
        if (shg.getVerificationStatus() != ShgVerificationStatus.VERIFIED) {
            throw new ResourceNotFoundException("Self-Help Group is not publicly verified.");
        }
        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public ShgGroupDto getMyShgProfile(Long userId) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional
    public ShgGroupDto updateMyShgProfile(Long userId, UpdateShgProfileRequest request) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        if (request.getRegistrationNumber() != null && !request.getRegistrationNumber().isBlank()) {
            String reg = request.getRegistrationNumber().trim();
            if (!reg.equals(shg.getRegistrationNumber()) && shgGroupRepository.existsByRegistrationNumber(reg)) {
                throw new BadRequestException("Registration number is already in use.");
            }
            shg.setRegistrationNumber(reg);
        }
        shg.setGroupName(request.getGroupName().trim());
        shg.setVillage(request.getVillage().trim());
        shg.setTaluka(request.getTaluka().trim());
        shg.setDistrict(request.getDistrict().trim());
        shg.setState(request.getState().trim());
        shg.setPincode(request.getPincode().trim());
        shg.setContactPerson(request.getContactPerson().trim());
        shg.setMobileNumber(request.getMobileNumber().trim());
        shg.setDescription(request.getDescription());
        if (request.getLogoUrl() != null) shg.setLogoUrl(request.getLogoUrl());
        if (request.getDocumentUrl() != null) shg.setDocumentUrl(request.getDocumentUrl());

        shg.getUser().setFullName(request.getContactPerson().trim());
        shg.getUser().setPhone(request.getMobileNumber().trim());

        shg = shgGroupRepository.save(shg);
        return mapper.toShgGroupDto(
                shg,
                shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()),
                productRepository.countByShgGroupId(shg.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public ShgDashboardDto getShgDashboard(Long userId) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        List<Product> products = productRepository.findByShgGroupIdOrderByCreatedAtDesc(shg.getId());

        long approvedProducts = products.stream()
                .filter(p -> p.getApprovalStatus() == ProductApprovalStatus.APPROVED)
                .count();
        long pendingProducts = products.stream()
                .filter(p -> p.getApprovalStatus() == ProductApprovalStatus.PENDING)
                .count();

        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        BigDecimal totalRevenue = orderItemRepository.sumShgRevenueExcludingStatus(shg.getId(), OrderStatus.CANCELLED);
        BigDecimal monthlyRevenue = orderItemRepository.sumShgRevenueSince(shg.getId(), OrderStatus.CANCELLED, startOfMonth);

        List<ShgDashboardDto.BestSellingProductDto> bestSellers = orderItemRepository
                .findTopSellingProductsByShg(shg.getId(), OrderStatus.CANCELLED)
                .stream()
                .limit(5)
                .map(row -> new ShgDashboardDto.BestSellingProductDto(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue(),
                        (BigDecimal) row[3]
                ))
                .toList();

        ShgDashboardDto dashboard = new ShgDashboardDto();
        dashboard.setShgGroupId(shg.getId());
        dashboard.setGroupName(shg.getGroupName());
        dashboard.setVerificationStatus(shg.getVerificationStatus());
        dashboard.setRejectionReason(shg.getRejectionReason());
        dashboard.setTotalMembers(shgMemberRepository.countByShgGroupIdAndActiveTrue(shg.getId()));
        dashboard.setTotalProducts(products.size());
        dashboard.setApprovedProducts(approvedProducts);
        dashboard.setPendingProducts(pendingProducts);
        dashboard.setTotalOrders(orderRepository.findOrdersByShgGroupId(shg.getId()).size());
        dashboard.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        dashboard.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
        dashboard.setBestSellingProducts(bestSellers);
        return dashboard;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShgMemberDto> getMembers(Long userId) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        return shgMemberRepository.findByShgGroupIdOrderByCreatedAtAsc(shg.getId())
                .stream()
                .map(mapper::toShgMemberDto)
                .toList();
    }

    @Override
    @Transactional
    public ShgMemberDto addMember(Long userId, ShgMemberRequest request) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        ShgMember member = new ShgMember();
        member.setShgGroup(shg);
        applyMemberFields(member, request);
        return mapper.toShgMemberDto(shgMemberRepository.save(member));
    }

    @Override
    @Transactional
    public ShgMemberDto updateMember(Long userId, Long memberId, ShgMemberRequest request) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        ShgMember member = shgMemberRepository.findByIdAndShgGroupId(memberId, shg.getId())
                .orElseThrow(() -> new ResourceNotFoundException("SHG member not found."));
        applyMemberFields(member, request);
        return mapper.toShgMemberDto(shgMemberRepository.save(member));
    }

    @Override
    @Transactional
    public void removeMember(Long userId, Long memberId) {
        ShgGroup shg = findByUserIdOrThrow(userId);
        ShgMember member = shgMemberRepository.findByIdAndShgGroupId(memberId, shg.getId())
                .orElseThrow(() -> new ResourceNotFoundException("SHG member not found."));
        shgMemberRepository.delete(member);
    }

    private ShgGroup findByUserIdOrThrow(Long userId) {
        return shgGroupRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG profile not found for this account."));
    }

    private void applyMemberFields(ShgMember member, ShgMemberRequest request) {
        member.setFullName(request.getFullName().trim());
        member.setRoleInGroup(request.getRoleInGroup().trim());
        member.setPhone(request.getPhone());
        member.setAge(request.getAge());
        member.setAadhaarLastFour(request.getAadhaarLastFour());
        member.setSkillArea(request.getSkillArea());
        member.setActive(request.isActive());
        member.setJoinedDate(request.getJoinedDate() != null ? request.getJoinedDate() : LocalDate.now());
    }
}
