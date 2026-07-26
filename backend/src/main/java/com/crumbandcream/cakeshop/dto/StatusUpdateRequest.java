package com.crumbandcream.cakeshop.dto;
import com.crumbandcream.cakeshop.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
public record StatusUpdateRequest(@NotNull OrderStatus status) {}
