package com.mahila.portal.repository;

import com.mahila.portal.entity.User;
import com.mahila.portal.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRoleName(RoleName roleName);
    List<User> findByRoleNameOrderByCreatedAtDesc(RoleName roleName);
}
