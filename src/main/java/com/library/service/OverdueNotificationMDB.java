package com.library.service;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;

@MessageDriven(name = "OverdueNotificationMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:app/jms/OverdueQueue"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue")
})
public class OverdueNotificationMDB implements MessageListener {
    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                String text = ((TextMessage) message).getText();
                System.out.println("\n==================================================");
                System.out.println("🔔 [JMS MDB NHẬN TIN NHẮN] " + text);
                System.out.println("📧 Hệ thống đang gửi email nhắc nhở cho độc giả...");
                System.out.println("==================================================\n");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi nhận JMS Message: " + e.getMessage());
        }
    }
}