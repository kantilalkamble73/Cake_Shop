package com.crumbandcream.cakeshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record OrderRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 1000) String deliveryAddress,
        @Size(max = 500) String deliveryNote,
        @NotNull @Future LocalDateTime deliveryDate,
        @NotEmpty List<@Valid OrderLineRequest> items
) {
    public record OrderLineRequest(@NotNull Long productId, @NotNull @Min(1) @Max(20) Integer quantity) {}
}
