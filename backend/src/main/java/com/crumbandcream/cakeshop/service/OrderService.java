package com.crumbandcream.cakeshop.service;

import com.crumbandcream.cakeshop.dto.*;
import com.crumbandcream.cakeshop.exception.NotFoundException;
import com.crumbandcream.cakeshop.model.*;
import com.crumbandcream.cakeshop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {
    private static final BigDecimal FREE_DELIVERY_MINIMUM = BigDecimal.valueOf(999);
    private static final BigDecimal STANDARD_DELIVERY = BigDecimal.valueOf(99);
    private final OrderRepository orders;
    private final ProductService products;
    public OrderService(OrderRepository orders, ProductService products) { this.orders = orders; this.products = products; }

    @Transactional
    public OrderResponse create(OrderRequest request) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("CC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
        order.setCustomerName(request.customerName().trim()); order.setEmail(request.email().trim().toLowerCase()); order.setPhone(request.phone().trim());
        order.setDeliveryAddress(request.deliveryAddress().trim()); order.setDeliveryNote(request.deliveryNote()); order.setDeliveryDate(request.deliveryDate()); order.setStatus(OrderStatus.CONFIRMED);
        BigDecimal subtotal = BigDecimal.ZERO;
        Set<Long> seen = new HashSet<>();
        for (OrderRequest.OrderLineRequest line : request.items()) {
            if (!seen.add(line.productId())) throw new IllegalArgumentException("Each cake can only appear once in the basket");
            Product product = products.productOrThrow(line.productId());
            if (!product.getAvailable() || product.getStock() < line.quantity()) throw new IllegalArgumentException(product.getName() + " is no longer available in that quantity");
            product.setStock(product.getStock() - line.quantity());
            OrderItem item = new OrderItem(order, product, line.quantity());
            order.getItems().add(item);
            subtotal = subtotal.add(item.getLineTotal());
        }
        BigDecimal delivery = subtotal.compareTo(FREE_DELIVERY_MINIMUM) >= 0 ? BigDecimal.ZERO : STANDARD_DELIVERY;
        order.setSubtotal(subtotal); order.setDeliveryFee(delivery); order.setTotal(subtotal.add(delivery));
        return OrderResponse.from(orders.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse get(String orderNumber) { return OrderResponse.from(orders.findByOrderNumber(orderNumber).orElseThrow(() -> new NotFoundException("Order not found"))); }
    @Transactional(readOnly = true)
    public List<OrderResponse> list() { return orders.findAll().stream().sorted(Comparator.comparing(CustomerOrder::getCreatedAt).reversed()).map(OrderResponse::from).toList(); }
    @Transactional
    public OrderResponse updateStatus(Long id, StatusUpdateRequest request) {
        CustomerOrder order = orders.findById(id).orElseThrow(() -> new NotFoundException("Order not found"));
        order.setStatus(request.status()); return OrderResponse.from(order);
    }
}
