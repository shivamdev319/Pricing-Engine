package com.herocycles.pricing.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "parts")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Part {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category; // FRAME, GEAR_SET, TYRE

    @Column(unique = true, nullable = false)
    private String sku;

    public Part(String name, String category, String sku) {
        this.name = name;
        this.category = category;
        this.sku = sku;
    }
}
