package com.crumbandcream.cakeshop.controller;

import com.crumbandcream.cakeshop.dto.*;
import com.crumbandcream.cakeshop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService products;
    public ProductController(ProductService products) { this.products = products; }
    @GetMapping public List<ProductResponse> list(@RequestParam(required = false) String category, @RequestParam(required = false) String search, @RequestParam(defaultValue = "featured") String sort, @RequestParam(defaultValue = "false") boolean includeInactive) { return products.list(category, search, sort, includeInactive); }
    @GetMapping("/{id}") public ProductResponse get(@PathVariable Long id) { return products.get(id); }
    @PostMapping public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(products.create(request)); }
    @PutMapping("/{id}") public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) { return products.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { products.delete(id); }
}
