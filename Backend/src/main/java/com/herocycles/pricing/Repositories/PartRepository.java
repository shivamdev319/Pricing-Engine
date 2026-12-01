package com.herocycles.pricing.Repositories;

import com.herocycles.pricing.Model.Part;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Long> {
}

