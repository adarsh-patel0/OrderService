package com.example.order_service.Client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/payments/initiate/{provider}")
    String initiatePayment(@PathVariable("provider") String provider, @RequestBody Map<String, Object> PaymentRequest);

}
