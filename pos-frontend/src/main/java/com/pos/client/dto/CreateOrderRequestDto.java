package com.pos.client.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequestDto{
    private Long tableId;
    private String notes;
    private List<ItemDto> items;

    @Data
    public static class ItemDto{
        private Long productId;
        private Integer quantity;
        private String notes;

        public ItemDto(Long productId, Integer quantity){
            this.productId = productId;
            this.quantity  = quantity;
        }
    }
}