package com.herocycles.pricing.Repositories;

import com.herocycles.pricing.Model.CycleConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CycleConfigurationRepository extends JpaRepository<CycleConfiguration, Long> {
}
