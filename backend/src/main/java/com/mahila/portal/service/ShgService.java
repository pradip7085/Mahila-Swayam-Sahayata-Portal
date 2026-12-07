package com.mahila.portal.service;

import com.mahila.portal.dto.shg.*;
import java.util.List;

public interface ShgService {
    List<ShgGroupDto> getVerifiedShgDirectory(String district);
    ShgGroupDto getPublicShgDetails(Long shgId);
    ShgGroupDto getMyShgProfile(Long userId);
    ShgGroupDto updateMyShgProfile(Long userId, UpdateShgProfileRequest request);
    ShgDashboardDto getShgDashboard(Long userId);
    List<ShgMemberDto> getMembers(Long userId);
    ShgMemberDto addMember(Long userId, ShgMemberRequest request);
    ShgMemberDto updateMember(Long userId, Long memberId, ShgMemberRequest request);
    void removeMember(Long userId, Long memberId);
}
