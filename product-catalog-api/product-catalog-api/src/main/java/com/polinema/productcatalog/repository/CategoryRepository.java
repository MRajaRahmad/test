package com.polinema.productcatalog.repository;

import com.polinema.productcatalog.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Category> findByActiveTrue();

    long countByActiveTrue();

    List<Category> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :catId AND p.status = 'ACTIVE'")
    long countActiveProductsByCategoryId(@Param("catId") Long catId);
}
