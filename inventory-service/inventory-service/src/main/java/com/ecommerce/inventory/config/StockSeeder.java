package com.ecommerce.inventory.config;

import com.ecommerce.inventory.model.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StockSeeder implements CommandLineRunner{
    private static final Logger log = LoggerFactory.getLogger(StockSeeder.class);
    private final InventoryRepository inventoryRepository;

    public StockSeeder(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public void run(String... args) {
        if (inventoryRepository.count() == 0) {
            inventoryRepository.save(new InventoryItem("MACBOOK-PRO", 10));
            inventoryRepository.save(new InventoryItem("IPHONE-16", 20));
            log.info("Seeded default inventory items into MySQL.");
        }
    }
}
