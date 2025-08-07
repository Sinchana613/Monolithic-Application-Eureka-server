package com.example.order_service.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.feign.ProductClient;
import com.example.order_service.feign.PaymentClient;
import com.example.payment_service.entity.PaymentRequest;
import com.example.product_service.entity.Product;

@RestController
@RequestMapping("/orders")
public class OrderController {

	  @Autowired private ProductClient productClient;
	    @Autowired private PaymentClient paymentClient;

	    @PostMapping
	    public ResponseEntity<String> placeOrder(@RequestBody OrderRequest orderRequest) {
	        Product product = productClient.getProductById(orderRequest.getProductId());
	        if (product.getStock() < orderRequest.getQuantity()) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Insufficient stock.");
	        }

	        double totalAmount = product.getPrice() * orderRequest.getQuantity();
	        String paymentStatus = paymentClient.processPayment(new PaymentRequest("O5001", totalAmount, "Credit Card"));

	        if ("SUCCESS".equals(paymentStatus)) {
	            productClient.reduceStock(product.getId(), orderRequest.getQuantity());
	            return ResponseEntity.ok("Order Confirmed! Total Amount: $" + totalAmount);
	        } else {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Payment Failed.");
	        }
	    }
}
