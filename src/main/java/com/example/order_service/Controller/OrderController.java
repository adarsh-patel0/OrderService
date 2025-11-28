package com.example.order_service.Controller;

import com.example.order_service.Models.Order;
import com.example.order_service.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        return ResponseEntity.ok(orderService.createOrder(order));
    }

    @PostMapping("/update-status")
    public ResponseEntity<String> updatePaymentStatus(@RequestBody Map<String, String> request) {

        String orderId = request.get("orderId");
        String status = request.get("status");

        orderService.updatePaymentStatus(orderId, status);

        return ResponseEntity.ok("Status updated");
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }
}
