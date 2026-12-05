package com.techcrack.quizservice.kafka;

import com.techcrack.quizservice.model.emailNotification.EmailNotificationModel;
import com.techcrack.quizservice.notification.email.abstraction.EmailProducer;
import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class NotificationProducer {
    private KafkaTemplate<String, EmailNotificationModel> kafkaTemplate;
    private KafkaConfiguration kafkaConfiguration;

    public boolean produceEmailNotification(EmailProducer data) {
        if (data == null)
            return false;

        EmailNotificationModel emailNotificationModel = new EmailNotificationModel(
                UUID.randomUUID(),
                data.to(),
                data.subject(),
                data.body()
        );

        try {
            kafkaTemplate.send(kafkaConfiguration.getNotificationTopic(), "email-notify", emailNotificationModel);
        } catch (Exception e) {
            return false;
        }

        return true;
    }
}
