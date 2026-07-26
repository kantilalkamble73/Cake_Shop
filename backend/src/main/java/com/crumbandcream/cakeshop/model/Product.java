package com.crumbandcream.cakeshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, unique = true, length = 140) private String slug;
    @Column(length = 1200) private String description;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal price;
    @Column(precision = 10, scale = 2) private BigDecimal originalPrice;
    @Column(nullable = false) private Integer stock = 0;
    @Column(nullable = false) private Boolean featured = false;
    @Column(nullable = false) private Boolean eggless = false;
    @Column(nullable = false) private Boolean available = true;
    private String imageUrl;
    private String flavor;
    private String sizeLabel;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "category_id") private Category category;
    public Product() {}
    public Long getId() { return id; } public String getName() { return name; } public String getSlug() { return slug; }
    public String getDescription() { return description; } public BigDecimal getPrice() { return price; } public BigDecimal getOriginalPrice() { return originalPrice; }
    public Integer getStock() { return stock; } public Boolean getFeatured() { return featured; } public Boolean getEggless() { return eggless; }
    public Boolean getAvailable() { return available; } public String getImageUrl() { return imageUrl; } public String getFlavor() { return flavor; }
    public String getSizeLabel() { return sizeLabel; } public Category getCategory() { return category; }
    public void setName(String v) { name = v; } public void setSlug(String v) { slug = v; } public void setDescription(String v) { description = v; }
    public void setPrice(BigDecimal v) { price = v; } public void setOriginalPrice(BigDecimal v) { originalPrice = v; } public void setStock(Integer v) { stock = v; }
    public void setFeatured(Boolean v) { featured = v; } public void setEggless(Boolean v) { eggless = v; } public void setAvailable(Boolean v) { available = v; }
    public void setImageUrl(String v) { imageUrl = v; } public void setFlavor(String v) { flavor = v; } public void setSizeLabel(String v) { sizeLabel = v; }
    public void setCategory(Category v) { category = v; }
}
