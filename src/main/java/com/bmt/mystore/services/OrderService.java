
package com.bmt.mystore.services;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bmt.mystore.models.CustomerOrder;
import com.bmt.mystore.models.OrderItem;
import com.bmt.mystore.models.Product;
import com.bmt.mystore.repositories.CustomerOrderRepository;
import com.bmt.mystore.repositories.OrderItemRepository;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;

    public OrderService(CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductService productService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productService = productService;
    }

    @Transactional
    public CustomerOrder placeOrder(String customerName, String customerEmail,
            String phone, String address, Map<Long, Integer> cart) {

        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setPhone(phone);
        order.setAddress(address);

        double totalAmount = 0;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {

            Product product = productService.getProductById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            int quantity = entry.getValue();

            if (quantity <= 0) {
                throw new IllegalArgumentException("Invalid quantity");
            }

            totalAmount += product.getPrice() * quantity;
        }

        order.setTotalAmount(totalAmount);

        CustomerOrder savedOrder = orderRepository.save(order);

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {

            Product product = productService.getProductById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            int quantity = entry.getValue();

            OrderItem item = new OrderItem();

            item.setOrderId(savedOrder.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setImageName(product.getImageName());
            item.setPrice(product.getPrice());
            item.setQuantity(quantity);
            item.setSubtotal(product.getPrice() * quantity);

            orderItemRepository.save(item);
        }

        return savedOrder;
    }

    // Get all customer orders
    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order items using order ID
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    // Get individual order
    public CustomerOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    // Update order status
    public void updateOrderStatus(Long id, String status) {
        CustomerOrder order = getOrderById(id);
        order.setStatus(status);
        orderRepository.save(order);
    }

    // Get orders belonging to a specific customer
    public List<CustomerOrder> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmailOrderByOrderDateDesc(email);
    }
}
