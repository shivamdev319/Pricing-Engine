package com.herocycles.pricing.config;

import com.herocycles.pricing.Model.CycleConfiguration;
import com.herocycles.pricing.Model.Part;
import com.herocycles.pricing.Model.PartPrice;
import com.herocycles.pricing.Repositories.CycleConfigurationRepository;
import com.herocycles.pricing.Repositories.PartPriceRepository;
import com.herocycles.pricing.Repositories.PartRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PartRepository partRepo;
    private final PartPriceRepository priceRepo;
    private final CycleConfigurationRepository configRepo;

    public DataSeeder(PartRepository partRepo, PartPriceRepository priceRepo, CycleConfigurationRepository configRepo) {
        this.partRepo = partRepo;
        this.priceRepo = priceRepo;
        this.configRepo = configRepo;
    }

    @Override
    public void run(String... args) {
        if (partRepo.count() > 0) return;

        // 1. Create Parts
        Part steelFrame = partRepo.save(new Part("High-Tensile Steel Frame", "FRAME", "FRM-STL-01"));
        Part alloyFrame = partRepo.save(new Part("Lightweight Alloy Frame", "FRAME", "FRM-ALY-02"));
        Part singleGear = partRepo.save(new Part("Single-Speed Drivetrain", "GEAR_SET", "GR-SGL-01"));
        Part shimanoGear = partRepo.save(new Part("Shimano 21-Speed Gear Set", "GEAR_SET", "GR-21S-02"));
        Part standardTyre = partRepo.save(new Part("Hero 26-inch Standard Tyre", "TYRE", "TYR-26-01"));

        // 2. Add Time-Varying Prices
        priceRepo.save(new PartPrice(steelFrame, new BigDecimal("1800.00"), LocalDate.of(2026, 1, 1), null));
        priceRepo.save(new PartPrice(alloyFrame, new BigDecimal("3200.00"), LocalDate.of(2026, 1, 1), null));
        priceRepo.save(new PartPrice(singleGear, new BigDecimal("650.00"), LocalDate.of(2026, 1, 1), null));
        priceRepo.save(new PartPrice(shimanoGear, new BigDecimal("2100.00"), LocalDate.of(2026, 1, 1), null));

        // Tyre: Rs. 200 (Jan - Nov) -> Rs. 230 (Dec onwards)
        priceRepo.save(new PartPrice(standardTyre, new BigDecimal("200.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 11, 30)));
        priceRepo.save(new PartPrice(standardTyre, new BigDecimal("230.00"),
                LocalDate.of(2026, 12, 1), null));

        // 3. Create Cycle Configurations
        CycleConfiguration ranger = new CycleConfiguration("Hero Ranger City", "Everyday commuter bike");
        ranger.addComponent(steelFrame, 1);
        ranger.addComponent(singleGear, 1);
        ranger.addComponent(standardTyre, 2);
        configRepo.save(ranger);

        CycleConfiguration sprintPro = new CycleConfiguration("Hero Sprint Pro 21S", "Mountain and trail bike");
        sprintPro.addComponent(alloyFrame, 1);
        sprintPro.addComponent(shimanoGear, 1);
        sprintPro.addComponent(standardTyre, 2);
        configRepo.save(sprintPro);
    }
}
