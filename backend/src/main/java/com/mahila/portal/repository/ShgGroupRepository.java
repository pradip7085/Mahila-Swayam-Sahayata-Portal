package com.mahila.portal.repository;

import com.mahila.portal.entity.ShgGroup;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShgGroupRepository extends JpaRepository<ShgGroup, Long> {
    Optional<ShgGroup> findByUserId(Long userId);
    boolean existsByRegistrationNumber(String registrationNumber);
    long countByVerificationStatus(ShgVerificationStatus status);
    List<ShgGroup> findByVerificationStatusOrderByCreatedAtDesc(ShgVerificationStatus status);
    List<ShgGroup> findAllByOrderByCreatedAtDesc();
    List<ShgGroup> findByVerificationStatusAndDistrictIgnoreCaseOrderByGroupNameAsc(ShgVerificationStatus status, String district);
}
