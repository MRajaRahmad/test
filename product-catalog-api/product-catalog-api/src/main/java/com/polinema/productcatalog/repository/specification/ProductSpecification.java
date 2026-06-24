package com.polinema.productcatalog.repository.specification;

import com.polinema.productcatalog.dto.filter.ProductFilter;
import com.polinema.productcatalog.model.entity.Product;
import com.polinema.productcatalog.model.entity.ProductStatus;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filterBy(ProductFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String pattern = "%" + filter.getKeyword().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            if (filter.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), filter.getCategoryId()));
            }

            if (filter.getMinPrice() != null) {
                predicates.add(cb.ge(root.get("price"), filter.getMinPrice()));
            }

            if (filter.getMaxPrice() != null) {
                predicates.add(cb.le(root.get("price"), filter.getMaxPrice()));
            }

            if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
                try {
                    ProductStatus status = ProductStatus.valueOf(filter.getStatus().toUpperCase());
                    predicates.add(cb.equal(root.get("status"), status));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid status mapping in filters
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
