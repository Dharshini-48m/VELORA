
package com.bmt.mystore.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bmt.mystore.models.Product;
import com.bmt.mystore.services.ProductService;

@Controller
public class CartController {

    private final ProductService productService;

    public CartController(ProductService productService) {
        this.productService = productService;
    }

    // VIEW CART
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        List<CartItem> cartItems = new ArrayList<>();
        double cartTotal = 0;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {

            Product product = productService
                    .getProductById(entry.getKey())
                    .orElse(null);

            if (product != null) {

                int quantity = entry.getValue();

                double total = product.getPrice() * quantity;

                cartItems.add(new CartItem(product, quantity, total));

                cartTotal += total;
            }
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);

        return "cart";
    }

    // ADD TO CART
    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam Long productId,
            HttpSession session) {

        Product product = productService.getProductById(productId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Product not found"));

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        cart.put(product.getId(),
                cart.getOrDefault(product.getId(), 0) + 1);

        session.setAttribute("cart", cart);

        return "redirect:/cart";
    }

    // UPDATE QUANTITY
    @PostMapping("/cart/update")
    public String updateQuantity(
            @RequestParam Long productId,
            @RequestParam int quantity,
            HttpSession session) {

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart != null && cart.containsKey(productId)) {

            if (quantity > 0) {
                cart.put(productId, quantity);
            } else {
                cart.remove(productId);
            }

            session.setAttribute("cart", cart);
        }

        return "redirect:/cart";
    }

    // REMOVE FROM CART
    @PostMapping("/cart/remove")
    public String removeFromCart(
            @RequestParam Long productId,
            HttpSession session) {

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart != null) {
            cart.remove(productId);
            session.setAttribute("cart", cart);
        }

        return "redirect:/cart";
    }

    // CART ITEM CLASS
    public static class CartItem {

        private Product product;
        private int quantity;
        private double total;

        public CartItem(Product product, int quantity, double total) {
            this.product = product;
            this.quantity = quantity;
            this.total = total;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getTotal() {
            return total;
        }
    }
}
