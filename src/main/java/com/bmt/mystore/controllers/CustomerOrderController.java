
package com.bmt.mystore.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bmt.mystore.services.OrderService;

@Controller
public class CustomerOrderController {

    private final OrderService orderService;

    public CustomerOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/customer/orders")
    public String myOrders(Principal principal, Model model) {

        String customerEmail = principal.getName();

        model.addAttribute("orders",
                orderService.getOrdersByCustomerEmail(customerEmail));

        return "customer-orders";
    }
}
