package com.pos.client.dto;

import lombok.Data;

@Data
public class CategoryRequestDto{
    private String name;
    private String description;
    private Boolean active;
}