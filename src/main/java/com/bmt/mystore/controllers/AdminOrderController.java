
package com.bmt.mystore.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bmt.mystore.models.CustomerOrder;
import com.bmt.mystore.services.OrderService;

@Controller
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // View all orders
    @GetMapping("/admin/orders")
    public String viewOrders(Model model) {

        model.addAttribute("orders", orderService.getAllOrders());

        return "admin-orders";
    }

    // View individual order details
    @GetMapping("/admin/orders/view/{id}")
    public String viewOrderDetails(@PathVariable Long id, Model model) {

        CustomerOrder order = orderService.getOrderById(id);

        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderService.getOrderItems(id));

        return "order-details";
    }

    // Update order status
    @PostMapping("/admin/orders/update-status/{id}")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        if (!status.equals("PLACED")
                && !status.equals("SHIPPED")
                && !status.equals("DELIVERED")
                && !status.equals("CANCELLED")) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Invalid order status.");

            return "redirect:/admin/orders";
        }

        orderService.updateOrderStatus(id, status);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Order status updated successfully!");

        return "redirect:/admin/orders";
    }
}
