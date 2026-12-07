package com.mahila.portal.repository;

import com.mahila.portal.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrueOrderByIdAsc();
    Optional<Category> findBySlug(String slug);
    boolean existsByNameEnIgnoreCase(String nameEn);
    boolean existsBySlug(String slug);
}
