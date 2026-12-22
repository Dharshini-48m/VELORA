
package com.bmt.mystore.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bmt.mystore.models.Product;
import com.bmt.mystore.repositories.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Save product
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Delete product
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Search products by name and category
    public List<Product> searchProducts(String name, String category) {
        return productRepository
                .findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(
                        name, category);
    }
}
