package com.inventory.alert.service;

import com.inventory.alert.entity.Product;
import com.inventory.alert.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryScheduler {

    private final ProductRepository productRepository;
    private final EmailAlertService emailAlertService;

    // every 60 seconds default
    @Scheduled(fixedRateString = "${inventory.alert.check-rate-ms}")
    public void checkLowStock() {

        List<Product> products = productRepository.findAll();

        for (Product p : products) {

            // Below threshold
            if (p.getQuantity() <= p.getThreshold() && !p.isAlertSent()) {
                emailAlertService.sendLowStockAlert(p);
                p.setAlertSent(true);
                productRepository.save(p);
            }

            // Reset alert flag when stock is replenished
            if (p.getQuantity() > p.getThreshold() && p.isAlertSent()) {
                p.setAlertSent(false);
                productRepository.save(p);
            }
        }
    }
}
