
package com.bmt.mystore.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bmt.mystore.models.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(
            String name, String category);
}
