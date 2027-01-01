package com.joelsongho.portfolio_api.project.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ProjectReorderRequest(
        @NotEmpty(message = "{validation.project.reorder.empty}")
        List<@Valid OrderItem> items
) {
    public record OrderItem(
            @NotNull(message = "{validation.project.id.required}")
            Long id,

            @Min(value = 0, message = "{validation.display_order.min}")
            int displayOrder
    ) {
    }
}
