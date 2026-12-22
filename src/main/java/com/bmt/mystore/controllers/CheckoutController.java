
package com.bmt.mystore.controllers;

import java.security.Principal;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bmt.mystore.models.CustomerOrder;
import com.bmt.mystore.services.OrderService;

@Controller
public class CheckoutController {

    private final OrderService orderService;

    public CheckoutController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CHECKOUT PAGE
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        return "checkout";
    }

    // PLACE ORDER
    @PostMapping("/checkout/place-order")
    public String placeOrder(
            @RequestParam String customerName,
            @RequestParam String phone,
            @RequestParam String address,
            Principal principal,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        if (customerName.isBlank()
                || phone.isBlank()
                || address.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please fill all delivery details."
            );

            return "redirect:/checkout";
        }

        CustomerOrder order = orderService.placeOrder(
                customerName,
                principal.getName(),
                phone,
                address,
                cart
        );

        // CLEAR CART AFTER SUCCESSFUL ORDER
        session.removeAttribute("cart");

        return "redirect:/order-success/" + order.getId();
    }

    // ORDER SUCCESS PAGE
    @GetMapping("/order-success/{id}")
    public String orderSuccess(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("orderId", id);

        return "order-success";
    }
}
