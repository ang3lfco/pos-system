package com.pos.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "business_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessConfig{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true, length = 80)
    private String key;

    @Column(name = "config_value", length = 500)
    private String value;

    @Column(length = 255)
    private String description;
}