package com.herocycles.pricing.Service;

import com.herocycles.pricing.Model.ConfigurationPart;
import com.herocycles.pricing.Model.CycleConfiguration;
import com.herocycles.pricing.Model.Part;
import com.herocycles.pricing.Model.PartPrice;
import com.herocycles.pricing.Repositories.CycleConfigurationRepository;
import com.herocycles.pricing.Repositories.PartPriceRepository;
import com.herocycles.pricing.Repositories.PartRepository;
import com.herocycles.pricing.dto.CyclePriceResponse;
import com.herocycles.pricing.dto.PriceBreakdownItem;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class PricingService {
    private final CycleConfigurationRepository configRepo;
    private final PartRepository partRepo;
    private final PartPriceRepository priceRepo;

    public CyclePriceResponse calculateCyclePrice(Long configId, LocalDate pricingDate) {
        LocalDate effectiveDate = (pricingDate != null) ? pricingDate : LocalDate.now();

        CycleConfiguration config = configRepo.findById(configId)
                .orElseThrow(() -> new RuntimeException("Cycle configuration not found: " + configId));

        List<PriceBreakdownItem> breakdown = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (ConfigurationPart cp : config.getComponents()) {
            Part part = cp.getPart();
            List<PartPrice> activePrices = priceRepo.findActivePriceOnDate(part.getId(), effectiveDate);

            if (activePrices.isEmpty()) {
                throw new RuntimeException("No price configured for " + part.getName() + " on " + effectiveDate);
            }

            BigDecimal unitPrice = activePrices.get(0).getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cp.getQuantity()));
            totalPrice = totalPrice.add(lineTotal);

            breakdown.add(new PriceBreakdownItem(
                    part.getName(),
                    part.getCategory(),
                    cp.getQuantity(),
                    unitPrice,
                    lineTotal
            ));
        }

        return new CyclePriceResponse(config.getId(), config.getModelName(), effectiveDate, totalPrice, breakdown);
    }
    @Transactional
    public PartPrice updatePartPrice(Long partId, BigDecimal newPrice, LocalDate effectiveFrom) {
        Part part = partRepo.findById(partId)
                .orElseThrow(() -> new RuntimeException("Part not found: " + partId));

        // Close out the currently active open-ended price window
        Optional<PartPrice> currentActive = priceRepo.findFirstByPartIdAndEffectiveToIsNullOrderByEffectiveFromDesc(partId);
        if (currentActive.isPresent()) {
            PartPrice oldPrice = currentActive.get();
            if (!effectiveFrom.isAfter(oldPrice.getEffectiveFrom())) {
                throw new RuntimeException("New effective date must be after " + oldPrice.getEffectiveFrom());
            }
            oldPrice.setEffectiveTo(effectiveFrom.minusDays(1));
            priceRepo.save(oldPrice);
        }

        PartPrice nextPrice = new PartPrice(part, newPrice, effectiveFrom, null);
        return priceRepo.save(nextPrice);
    }
}
