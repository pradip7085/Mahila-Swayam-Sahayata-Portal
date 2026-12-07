package com.mahila.portal.repository;

import com.mahila.portal.entity.Role;
import com.mahila.portal.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
