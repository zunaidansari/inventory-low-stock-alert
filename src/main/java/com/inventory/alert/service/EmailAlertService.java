package com.inventory.alert.service;

import com.inventory.alert.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailAlertService {

    private final JavaMailSender mailSender;

    @Value("${inventory.alert.recipient}")
    private String alertRecipient;

    public void sendLowStockAlert(Product product) {

        String subject = "Low Stock Alert: " + product.getName();

        String text = String.format(
                "Product %s (SKU: %s) is low on stock.\nCurrent Quantity: %d\nThreshold: %d",
                product.getName(),
                product.getSku(),
                product.getQuantity(),
                product.getThreshold()
        );

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(alertRecipient);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}
