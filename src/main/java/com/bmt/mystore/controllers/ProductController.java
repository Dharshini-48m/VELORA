
package com.bmt.mystore.controllers;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.bmt.mystore.models.Product;
import com.bmt.mystore.services.ProductService;
import com.bmt.mystore.services.ProductImageService;

@Controller
public class ProductController {

    private final ProductService productService;
    private final ProductImageService productImageService;

    public ProductController(
            ProductService productService,
            ProductImageService productImageService) {

        this.productService = productService;
        this.productImageService = productImageService;
    }

    @GetMapping("/admin/products")
    public String products(Model model) {

        model.addAttribute("products",
                productService.getAllProducts());

        return "products";
    }

    @GetMapping("/admin/products/add")
    public String addProduct(Model model) {

        model.addAttribute("product", new Product());

        return "add-product";
    }

    @PostMapping("/admin/products/save")
    public String saveProduct(
            @ModelAttribute Product product,
            @RequestParam("imageFile") MultipartFile imageFile) {

        try {

            if (!imageFile.isEmpty()) {

                String imageName =
                        productImageService.uploadImage(imageFile);

                product.setImageName(imageName);

            } else if (product.getId() != null) {

                Product existingProduct =
                        productService.getProductById(product.getId())
                        .orElseThrow(() ->
                            new IllegalArgumentException("Invalid product ID"));

                product.setImageName(existingProduct.getImageName());
            }

            productService.saveProduct(product);

            return "redirect:/admin/products";

        } catch (IOException e) {

            throw new RuntimeException("Image upload failed", e);
        }
    }

    @GetMapping("/admin/products/edit/{id}")
    public String editProduct(
            @PathVariable Long id, Model model) {

        Product product = productService.getProductById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Invalid product ID"));

        model.addAttribute("product", product);

        return "edit-product";
    }

    @PostMapping("/admin/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return "redirect:/admin/products";
    }

    // PRODUCT DETAILS PAGE
    @GetMapping("/shop/product/{id}")
    public String viewProduct(
            @PathVariable Long id, Model model) {

        Product product = productService.getProductById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Product not found"));

        model.addAttribute("product", product);

        return "product-details";
    }
}
