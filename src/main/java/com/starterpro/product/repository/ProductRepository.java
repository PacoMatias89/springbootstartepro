package com.starterpro.product.repository;

import com.starterpro.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence layer for {@link Product}. JpaRepository provides paging and sorting out of the box.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {}
