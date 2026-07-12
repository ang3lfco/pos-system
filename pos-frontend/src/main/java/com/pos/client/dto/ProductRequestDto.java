package com.pos.client.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequestDto{
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal cost;
    private Integer stock;
    private Boolean trackStock;
    private Long categoryId;
    private Boolean active;
}
