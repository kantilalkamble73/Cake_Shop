package com.crumbandcream.cakeshop.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 1200) String description,
        @NotNull @DecimalMin(value = "0.01") BigDecimal price,
        @DecimalMin(value = "0.01") BigDecimal originalPrice,
        @NotNull @Min(0) Integer stock,
        @NotBlank String categorySlug,
        String imageUrl, String flavor, String sizeLabel,
        Boolean featured, Boolean eggless, Boolean available
) {}
