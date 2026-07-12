package com.pos.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest{
    @NotBlank
    private String sku;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @DecimalMin("0.00")
    private BigDecimal cost;

    @NotNull
    @Min(0)
    private Integer stock;

    @NotNull
    private Boolean trackStock;

    @NotNull
    private Long categoryId;

    private Boolean active = true;
}