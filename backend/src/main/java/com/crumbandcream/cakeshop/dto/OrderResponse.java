package com.crumbandcream.cakeshop.dto;

import com.crumbandcream.cakeshop.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String orderNumber, String customerName, String email, String phone, String deliveryAddress,
                            String deliveryNote, LocalDateTime deliveryDate, OrderStatus status, BigDecimal subtotal,
                            BigDecimal deliveryFee, BigDecimal total, LocalDateTime createdAt, List<Line> items) {
    public record Line(Long productId, String productName, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
    public static OrderResponse from(CustomerOrder o) {
        return new OrderResponse(o.getId(), o.getOrderNumber(), o.getCustomerName(), o.getEmail(), o.getPhone(), o.getDeliveryAddress(), o.getDeliveryNote(), o.getDeliveryDate(), o.getStatus(), o.getSubtotal(), o.getDeliveryFee(), o.getTotal(), o.getCreatedAt(), o.getItems().stream().map(i -> new Line(i.getProductId(), i.getProductName(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal())).toList());
    }
}
