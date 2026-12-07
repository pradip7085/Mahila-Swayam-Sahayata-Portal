package com.mahila.portal.repository;

import com.mahila.portal.entity.ShgMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShgMemberRepository extends JpaRepository<ShgMember, Long> {
    List<ShgMember> findByShgGroupIdOrderByCreatedAtAsc(Long shgGroupId);
    Optional<ShgMember> findByIdAndShgGroupId(Long id, Long shgGroupId);
    long countByShgGroupIdAndActiveTrue(Long shgGroupId);
}
