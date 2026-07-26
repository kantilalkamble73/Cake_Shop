package com.crumbandcream.cakeshop.dto;

import com.crumbandcream.cakeshop.model.Product;
import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String slug, String description, BigDecimal price, BigDecimal originalPrice,
                              Integer stock, Boolean featured, Boolean eggless, Boolean available, String imageUrl,
                              String flavor, String sizeLabel, String category) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getSlug(), p.getDescription(), p.getPrice(), p.getOriginalPrice(), p.getStock(), p.getFeatured(), p.getEggless(), p.getAvailable(), p.getImageUrl(), p.getFlavor(), p.getSizeLabel(), p.getCategory().getSlug());
    }
}
