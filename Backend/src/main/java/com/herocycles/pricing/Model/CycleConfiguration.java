package com.herocycles.pricing.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cycle_configurations")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CycleConfiguration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelName;

    private String description;

    @OneToMany(mappedBy = "configuration", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConfigurationPart> components = new ArrayList<>();

    public CycleConfiguration(String modelName, String description) {
        this.modelName = modelName;
        this.description = description;
    }

    public void addComponent(Part steelFrame, int i) {
    }
}
