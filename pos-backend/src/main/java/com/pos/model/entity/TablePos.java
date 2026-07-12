package com.pos.model.entity;

import com.pos.model.enums.TableStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tables_pos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TablePos{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer number;

    @Column(length = 50)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private TableStatus status = TableStatus.FREE;
}