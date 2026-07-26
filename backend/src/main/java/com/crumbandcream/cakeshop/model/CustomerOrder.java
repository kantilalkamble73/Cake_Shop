package com.crumbandcream.cakeshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 32) private String orderNumber;
    @Column(nullable = false) private String customerName;
    @Column(nullable = false) private String email;
    @Column(nullable = false) private String phone;
    @Column(nullable = false, length = 1000) private String deliveryAddress;
    private String deliveryNote;
    @Column(nullable = false) private LocalDateTime deliveryDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private OrderStatus status = OrderStatus.PENDING;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal subtotal;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal deliveryFee;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal total;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) private List<OrderItem> items = new ArrayList<>();
    @PrePersist void created() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; } public String getOrderNumber() { return orderNumber; } public String getCustomerName() { return customerName; }
    public String getEmail() { return email; } public String getPhone() { return phone; } public String getDeliveryAddress() { return deliveryAddress; }
    public String getDeliveryNote() { return deliveryNote; } public LocalDateTime getDeliveryDate() { return deliveryDate; } public OrderStatus getStatus() { return status; }
    public BigDecimal getSubtotal() { return subtotal; } public BigDecimal getDeliveryFee() { return deliveryFee; } public BigDecimal getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; } public List<OrderItem> getItems() { return items; }
    public void setOrderNumber(String v) { orderNumber = v; } public void setCustomerName(String v) { customerName = v; } public void setEmail(String v) { email = v; }
    public void setPhone(String v) { phone = v; } public void setDeliveryAddress(String v) { deliveryAddress = v; } public void setDeliveryNote(String v) { deliveryNote = v; }
    public void setDeliveryDate(LocalDateTime v) { deliveryDate = v; } public void setStatus(OrderStatus v) { status = v; } public void setSubtotal(BigDecimal v) { subtotal = v; }
    public void setDeliveryFee(BigDecimal v) { deliveryFee = v; } public void setTotal(BigDecimal v) { total = v; }
}
