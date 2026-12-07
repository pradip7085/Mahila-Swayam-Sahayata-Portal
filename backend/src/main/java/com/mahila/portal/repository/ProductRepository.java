package com.mahila.portal.repository;

import com.mahila.portal.entity.Product;
import com.mahila.portal.entity.enums.ProductApprovalStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    List<Product> findByShgGroupIdOrderByCreatedAtDesc(Long shgGroupId);

    List<Product> findByApprovalStatusOrderByCreatedAtDesc(ProductApprovalStatus status);

    long countByApprovalStatus(ProductApprovalStatus status);

    long countByShgGroupId(Long shgGroupId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
