package com.crumbandcream.cakeshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 60) private String name;
    @Column(nullable = false, unique = true, length = 80) private String slug;
    private String description;
    private String imageUrl;
    public Category() {}
    public Category(String name, String slug, String description, String imageUrl) { this.name = name; this.slug = slug; this.description = description; this.imageUrl = imageUrl; }
    public Long getId() { return id; } public String getName() { return name; } public String getSlug() { return slug; }
    public String getDescription() { return description; } public String getImageUrl() { return imageUrl; }
}
