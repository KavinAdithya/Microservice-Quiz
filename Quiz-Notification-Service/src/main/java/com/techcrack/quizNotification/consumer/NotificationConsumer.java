package com.techcrack.quizNotification.consumer;

import com.techcrack.quizNotification.config.KafkaConfiguration;
import com.techcrack.quizNotification.model.EmailNotificationModel;
import com.techcrack.quizNotification.notification.NotificationService;
import com.techcrack.quizNotification.repository.NotificationEventRepository;
import com.techcrack.quizNotification.service.NotificationDuplicateDecorator;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class NotificationConsumer {

    private final NotificationService<EmailNotificationModel> emailNotify;
    private final NotificationEventRepository notificationEventRepository;

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(
                    delay = 1000,
                    multiplier = 2.0
            ),
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(
            topics = "${app.kafka.notification-topic}",
            groupId = "notification-group",
            concurrency = "3")
    public void sendEmailNotify(EmailNotificationModel emailNotificationModel) {
        System.out.println("KAFKA DATA Consumed : " + emailNotificationModel);

        new NotificationDuplicateDecorator<>(emailNotify, notificationEventRepository)
                .sendNotification(emailNotificationModel);
    }

    @DltHandler
    public void handleDlt(EmailNotificationModel event) {

        System.err.println("Event permanently failed: " + event.getEventId());

        System.err.println("DLT event: " + event);
    }

}
