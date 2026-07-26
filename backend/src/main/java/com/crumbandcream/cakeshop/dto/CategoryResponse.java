package com.crumbandcream.cakeshop.dto;
import com.crumbandcream.cakeshop.model.Category;
public record CategoryResponse(Long id, String name, String slug, String description, String imageUrl) {
    public static CategoryResponse from(Category c) { return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getImageUrl()); }
}
