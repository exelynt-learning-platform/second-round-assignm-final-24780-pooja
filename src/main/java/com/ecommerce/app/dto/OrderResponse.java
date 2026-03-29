package com.ecommerce.app.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderResponse {
    private Long orderId;
    private String status;
    private BigDecimal totalPrice;
    private String shippingAddress;
    private List<OrderItemResponse> orderItems;
}
