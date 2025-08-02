package com.PrepareTest.playground.entities;

import jakarta.persistence.*;
import jdk.jfr.Description;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Builder
@Setter
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private BigDecimal price;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "category_id")
    private Category category;

    @JoinColumn(name = "description")
    private String description;


}
