package com.pos.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest{
    private Long tableId; // nullable: venta mostrador
    private String notes;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest{
        @NotNull
        private Long productId;

        @NotNull
        @Positive
        private Integer quantity;

        private String notes;
    }
}