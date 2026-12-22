
package com.bmt.mystore.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bmt.mystore.repositories.AppUserRepository;
import com.bmt.mystore.repositories.ProductRepository;
import com.bmt.mystore.services.OrderService;

@Controller
public class DashboardController {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;

    public DashboardController(
            AppUserRepository userRepository,
            ProductRepository productRepository,
            OrderService orderService) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderService = orderService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        List<com.bmt.mystore.models.CustomerOrder> orders =
                orderService.getAllOrders();

        double totalSales = orders.stream()
                .filter(order -> !"CANCELLED".equals(order.getStatus()))
                .mapToDouble(order -> order.getTotalAmount())
                .sum();

        model.addAttribute("totalProducts",
                productRepository.count());

        model.addAttribute("totalCustomers",
                userRepository.count());

        model.addAttribute("totalOrders",
                orders.size());

        model.addAttribute("totalSales",
                totalSales);

        model.addAttribute("recentOrders",
                orders.stream()
                    .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                    .limit(5)
                    .toList());

        model.addAttribute("placedOrders",
                orders.stream().filter(o -> "PLACED".equals(o.getStatus())).count());

        model.addAttribute("shippedOrders",
                orders.stream().filter(o -> "SHIPPED".equals(o.getStatus())).count());

        model.addAttribute("deliveredOrders",
                orders.stream().filter(o -> "DELIVERED".equals(o.getStatus())).count());

        model.addAttribute("cancelledOrders",
                orders.stream().filter(o -> "CANCELLED".equals(o.getStatus())).count());

        return "admin-dashboard";
    }
}
