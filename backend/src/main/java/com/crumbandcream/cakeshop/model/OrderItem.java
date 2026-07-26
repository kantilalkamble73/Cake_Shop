package com.crumbandcream.cakeshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false) private CustomerOrder order;
    @Column(nullable = false) private Long productId;
    @Column(nullable = false) private String productName;
    @Column(nullable = false) private Integer quantity;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal unitPrice;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal lineTotal;
    public OrderItem() {}
    public OrderItem(CustomerOrder order, Product product, int quantity) { this.order = order; productId = product.getId(); productName = product.getName(); this.quantity = quantity; unitPrice = product.getPrice(); lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    public Long getId() { return id; } public Long getProductId() { return productId; } public String getProductName() { return productName; }
    public Integer getQuantity() { return quantity; } public BigDecimal getUnitPrice() { return unitPrice; } public BigDecimal getLineTotal() { return lineTotal; }
}
