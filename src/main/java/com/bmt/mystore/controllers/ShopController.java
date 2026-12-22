
package com.bmt.mystore.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bmt.mystore.models.Product;
import com.bmt.mystore.services.ProductService;

@Controller
public class ShopController {

    private final ProductService productService;

    public ShopController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/shop")
    public String shop(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            Model model) {

        List<Product> products = productService.getAllProducts();

        if ((keyword != null && !keyword.isBlank())
                || (category != null && !category.isBlank())) {

            String searchName = keyword == null ? "" : keyword.trim();
            String searchCategory = category == null ? "" : category.trim();

            products = productService.searchProducts(
                    searchName, searchCategory);
        }

        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);

        return "shop";
    }
}
