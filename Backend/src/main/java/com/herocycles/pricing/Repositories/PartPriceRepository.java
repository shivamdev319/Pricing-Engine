package com.herocycles.pricing.Repositories;

import com.herocycles.pricing.Model.PartPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PartPriceRepository extends JpaRepository<PartPrice, Long> {
    @Query("SELECT pp FROM PartPrice pp WHERE pp.part.id = :partId " +
            "AND pp.effectiveFrom <= :targetDate " +
            "AND (pp.effectiveTo IS NULL OR pp.effectiveTo >= :targetDate) " +
            "ORDER BY pp.effectiveFrom DESC")
    List<PartPrice> findActivePriceOnDate(@Param("partId") Long partId, @Param("targetDate") LocalDate targetDate);

    Optional<PartPrice> findFirstByPartIdAndEffectiveToIsNullOrderByEffectiveFromDesc(Long partId);

    List<PartPrice> findByPartIdOrderByEffectiveFromDesc(Long partId);
}


