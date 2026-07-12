package com.pos.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest{
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    private String name;

    @Size(max = 255)
    private String description;

    private Boolean active = true;
}