package com.techcrack.quizservice.kafka;

import com.techcrack.quizservice.model.emailNotification.EmailNotificationModel;
import com.techcrack.quizservice.notification.email.abstraction.EmailProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationProducerTest {
    @Mock
    private KafkaTemplate<String, EmailNotificationModel> kafkaTemplate;
    @Mock
    private KafkaConfiguration kafkaConfiguration;
    @InjectMocks
    private NotificationProducer notificationProducer;

    @Test
    void produceEmailNotification_InvalidRequestData_Test() {
        assertFalse(notificationProducer.produceEmailNotification(null));

        verifyNoInteractions(kafkaConfiguration);
        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void produceEmailNotification_KafkaTemplateFailed_Test() {
        final EmailProducer emailProducer = mock(EmailProducer.class);

        when(emailProducer.to())
                .thenReturn("demo@gmail.com");
        when(emailProducer.subject())
                .thenReturn("Email test subject");
        when(emailProducer.body())
                .thenReturn("Quiz Email Test Body");

        when(kafkaConfiguration.getNotificationTopic())
                .thenReturn("test-topic");
        when(kafkaTemplate.send(any(), any(), any()))
                .thenThrow(new RuntimeException("Failed to produce email"));

        assertFalse(notificationProducer.produceEmailNotification(emailProducer));
    }
}