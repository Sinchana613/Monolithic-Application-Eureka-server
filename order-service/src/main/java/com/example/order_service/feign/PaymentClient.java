package com.example.order_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "payment-service")
public interface PaymentClient {
	 @PostMapping("/payments")
	    String processPayment(@RequestBody com.example.payment_service.entity.PaymentRequest request);
}
