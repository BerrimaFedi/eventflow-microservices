package com.example.notification.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener {

    @RabbitListener(queues = "reservation_queue")
    public void handleNotification(String message) {
        System.out.println("📢 [NOTIFICATION SERVICE] Received message: " + message);
        System.out.println("📧 [NOTIFICATION SERVICE] Sending confirmation email... Done.");
    }
}
