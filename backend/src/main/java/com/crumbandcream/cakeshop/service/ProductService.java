package com.crumbandcream.cakeshop.service;

import com.crumbandcream.cakeshop.dto.ProductRequest;
import com.crumbandcream.cakeshop.dto.ProductResponse;
import com.crumbandcream.cakeshop.exception.NotFoundException;
import com.crumbandcream.cakeshop.model.Category;
import com.crumbandcream.cakeshop.model.Product;
import com.crumbandcream.cakeshop.repository.CategoryRepository;
import com.crumbandcream.cakeshop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    public ProductService(ProductRepository products, CategoryRepository categories) { this.products = products; this.categories = categories; }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(String category, String search, String sort, boolean includeInactive) {
        String normalizedCategory = blankToNull(category);
        String normalizedSearch = blankToNull(search);
        List<Product> result = includeInactive ? products.findAllWithCategory() : products.findStoreProducts(normalizedCategory, normalizedSearch);
        if (includeInactive && normalizedCategory != null) result.removeIf(p -> !p.getCategory().getSlug().equals(normalizedCategory));
        if (includeInactive && normalizedSearch != null) { String q = normalizedSearch.toLowerCase(); result.removeIf(p -> !(p.getName().toLowerCase().contains(q) || p.getDescription().toLowerCase().contains(q))); }
        Comparator<Product> comparator = switch (sort == null ? "featured" : sort) {
            case "price-asc" -> Comparator.comparing(Product::getPrice);
            case "price-desc" -> Comparator.comparing(Product::getPrice).reversed();
            case "newest" -> Comparator.comparing(Product::getId).reversed();
            default -> Comparator.comparing(Product::getFeatured).reversed().thenComparing(Product::getId);
        };
        return result.stream().sorted(comparator).map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) { return ProductResponse.from(productOrThrow(id)); }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        apply(product, request, true);
        return ProductResponse.from(products.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productOrThrow(id);
        apply(product, request, false);
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) { products.delete(productOrThrow(id)); }

    @Transactional(readOnly = true)
    public Product productOrThrow(Long id) { return products.findWithCategoryById(id).orElseThrow(() -> new NotFoundException("Product not found")); }

    private void apply(Product p, ProductRequest r, boolean creating) {
        String slug = slugify(r.name());
        if (creating && products.existsBySlug(slug)) slug = slug + "-" + System.currentTimeMillis();
        p.setName(r.name().trim()); p.setSlug(slug); p.setDescription(r.description()); p.setPrice(r.price()); p.setOriginalPrice(r.originalPrice()); p.setStock(r.stock());
        p.setImageUrl(r.imageUrl()); p.setFlavor(r.flavor()); p.setSizeLabel(r.sizeLabel()); p.setFeatured(Boolean.TRUE.equals(r.featured())); p.setEggless(Boolean.TRUE.equals(r.eggless()));
        p.setAvailable(r.available() == null || r.available());
        Category category = categories.findBySlug(r.categorySlug()).orElseThrow(() -> new NotFoundException("Category not found"));
        p.setCategory(category);
    }
    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String slugify(String text) { return text.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", ""); }
}
