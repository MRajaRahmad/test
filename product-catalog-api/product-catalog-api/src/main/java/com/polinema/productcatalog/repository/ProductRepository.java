package com.polinema.productcatalog.repository;

import com.polinema.productcatalog.model.entity.Product;
import com.polinema.productcatalog.model.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);

    List<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status);

    List<Product> findByStockLessThanEqual(int threshold);

    long countByStockLessThanEqual(int threshold);

    long countByStatus(ProductStatus status);

    @Query("SELECT p FROM Product p JOIN FETCH p.category c " +
           "WHERE (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR c.id = :categoryId) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<Product> searchActive(@Param("keyword") String keyword,
                               @Param("categoryId") Long categoryId,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT c.name, COUNT(p), MIN(p.price), MAX(p.price), AVG(p.price) " +
           "FROM Product p JOIN p.category c WHERE p.status = 'ACTIVE' " +
           "GROUP BY c.name ORDER BY COUNT(p) DESC")
    List<Object[]> getPriceStatsByCategory();
}
