package com.pos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryDto{
    private Long id;
    private String name;
    private String description;
    private Boolean active;
    private Long productCount;
}