package com.herocycles.pricing.Controllers;

import com.herocycles.pricing.Model.CycleConfiguration;
import com.herocycles.pricing.Repositories.CycleConfigurationRepository;
import com.herocycles.pricing.Service.PricingService;
import com.herocycles.pricing.dto.CyclePriceResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/configurations")
@CrossOrigin(origins = "*")
public class PricingController {
    private final CycleConfigurationRepository configRepo;
    private final PricingService pricingService;

    public PricingController(CycleConfigurationRepository configRepo, PricingService pricingService) {
        this.configRepo = configRepo;
        this.pricingService = pricingService;
    }

    @GetMapping
    public List<CycleConfiguration> getAllConfigurations() {
        return configRepo.findAll();
    }

    @GetMapping("/{id}/price")
    public ResponseEntity<CyclePriceResponse> getCyclePrice(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(pricingService.calculateCyclePrice(id, date));
    }
}
