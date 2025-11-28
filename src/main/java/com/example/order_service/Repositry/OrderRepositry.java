package com.example.order_service.Repositry;



import com.example.order_service.Models.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepositry extends JpaRepository<Order, Long> {

    Order findByOrderId(String orderId);

    Order findByProviderOrderId(String providerOrderId);
}
