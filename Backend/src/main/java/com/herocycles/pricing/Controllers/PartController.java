package com.herocycles.pricing.Controllers;

import com.herocycles.pricing.dto.PriceUpdateRequest;
import com.herocycles.pricing.Model.Part;
import com.herocycles.pricing.Model.PartPrice;
import com.herocycles.pricing.Repositories.PartPriceRepository;
import com.herocycles.pricing.Repositories.PartRepository;
import com.herocycles.pricing.Service.PricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
@CrossOrigin(origins = "*")
public class PartController {
    private final PartRepository partRepo;
    private final PartPriceRepository priceRepo;
    private final PricingService pricingService;

    public PartController(PartRepository partRepo, PartPriceRepository priceRepo, PricingService pricingService) {
        this.partRepo = partRepo;
        this.priceRepo = priceRepo;
        this.pricingService = pricingService;
    }

    @GetMapping
    public List<Part> getAllParts() {
        return partRepo.findAll();
    }

    @PostMapping
    public Part createPart(@RequestBody Part part) {
        return partRepo.save(part);
    }

    @GetMapping("/{id}/prices")
    public List<PartPrice> getPriceHistory(@PathVariable Long id) {
        return priceRepo.findByPartIdOrderByEffectiveFromDesc(id);
    }

    @PostMapping("/{id}/prices")
    public ResponseEntity<PartPrice> addNewPrice(@PathVariable Long id, @RequestBody PriceUpdateRequest req) {
        PartPrice saved = pricingService.updatePartPrice(id, req.getPrice(), req.getEffectiveFrom());
        return ResponseEntity.ok(saved);
    }
}
