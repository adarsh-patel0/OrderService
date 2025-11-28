package com.example.order_service.Models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "orders")
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderId;
    private Long userId;
    private Long productId;
    private int quantity;
    private double totalPrice;
    private String PaymentLink;

    @Column(name = "provider_order_id")
    private String providerOrderId;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private OrderStatus status;

    private LocalDateTime createdAt;
}
