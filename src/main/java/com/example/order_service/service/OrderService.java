package com.example.order_service.service;

import com.example.order_service.Client.PaymentClient;
import com.example.order_service.Client.ProductClient;
import com.example.order_service.Client.UserClient;
import com.example.order_service.Models.Order;
import com.example.order_service.Models.OrderStatus;
import com.example.order_service.Repositry.OrderRepositry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepositry orderRepositry;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private PaymentClient paymentClient;

    // -------------------- CREATE ORDER --------------------

    public Order createOrder(Order order) {

        // Validate User
        if (!userClient.userExists(order.getUserId())) {
            throw new IllegalArgumentException("User not found with ID: " + order.getUserId());
        }

        // Validate Product
        if (!productClient.productExists(order.getProductId())) {
            throw new IllegalArgumentException("Product not found with ID: " + order.getProductId());
        }

        // Set defaults
        order.setStatus(order.getStatus() == null ? OrderStatus.Pending : order.getStatus());
        order.setCreatedAt(LocalDateTime.now());
        order.setOrderId("ORD-" + System.currentTimeMillis());

        // Save order
        Order savedOrder = orderRepositry.save(order);

        // Prepare payment initiation request
        Map<String, Object> paymentRequest = new HashMap<>();
        paymentRequest.put("orderId", savedOrder.getOrderId());
        paymentRequest.put("email", "customer@example.com");
        paymentRequest.put("phoneNumber", "9876543210");
        paymentRequest.put("amount", savedOrder.getTotalPrice());

        try {
            // Call Payment Service
            String paymentLink = paymentClient.initiatePayment("razorpay", paymentRequest);

            savedOrder.setPaymentLink(paymentLink);
            savedOrder.setStatus(OrderStatus.PaymentPending);
            orderRepositry.save(savedOrder);

        } catch (Exception e) {
            savedOrder.setStatus(OrderStatus.Canceled);
            orderRepositry.save(savedOrder);
            throw new RuntimeException("Payment initiation failed: " + e.getMessage(), e);
        }

        return savedOrder;
    }

    // -------------------- UPDATE PAYMENT STATUS --------------------

    public void updatePaymentStatus(String orderId, String status) {

        Order order = orderRepositry.findByOrderId(orderId);

        if (order == null) {
            throw new RuntimeException("Order not found: " + orderId);
        }

        OrderStatus newStatus = mapRazorpayStatus(status);
        order.setStatus(newStatus);

        orderRepositry.save(order);
    }

    // -------------------- MAP RAZORPAY STATUS --------------------

    public OrderStatus mapRazorpayStatus(String razorStatus) {
        if (razorStatus == null) return OrderStatus.Pending;

        switch (razorStatus.toLowerCase()) {
            case "captured":
                return OrderStatus.Confirmed;

            case "failed":
                return OrderStatus.Failed;

            case "created":
            case "authorized":
                return OrderStatus.PaymentPending;

            default:
                return OrderStatus.Pending;
        }
    }

    // -------------------- GET ALL ORDERS --------------------

    public List<Order> getAllOrders() {
        return orderRepositry.findAll();
    }
}
