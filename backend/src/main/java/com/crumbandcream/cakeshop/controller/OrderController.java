package com.crumbandcream.cakeshop.controller;
import com.crumbandcream.cakeshop.dto.*;
import com.crumbandcream.cakeshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }
    @PostMapping public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(orders.create(request)); }
    @GetMapping public List<OrderResponse> list() { return orders.list(); }
    @GetMapping("/{orderNumber}") public OrderResponse get(@PathVariable String orderNumber) { return orders.get(orderNumber); }
    @PatchMapping("/{id}/status") public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { return orders.updateStatus(id, request); }
}
