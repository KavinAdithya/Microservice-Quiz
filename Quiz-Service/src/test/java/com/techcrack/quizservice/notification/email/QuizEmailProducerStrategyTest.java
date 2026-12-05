package com.techcrack.quizservice.notification.email;

import com.techcrack.quizservice.exception.notification.EmailNotificationException;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.model.user.LoggedInUserDetail;
import com.techcrack.quizservice.notification.email.abstraction.EmailProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class QuizEmailProducerStrategyTest {

    @Mock
    private AuthenticationServiceClient authenticationServiceClient;

    @Test
    public void toTest() {
        when(authenticationServiceClient.getCurrentUser())
                .thenReturn(null);

        EmailProducer emailProducer = new QuizEmailProducerStrategy(authenticationServiceClient, null, null, null);

        assertThrows(EmailNotificationException.class, emailProducer::to);
    }

    @Test
    public void toSuccessTest() {
        final LoggedInUserDetail loggedInUserDetail = mock(LoggedInUserDetail.class);
        final String toEmail = "demo@gmail.com";

        when(authenticationServiceClient.getCurrentUser())
                .thenReturn(ResponseEntity.ok(loggedInUserDetail));
        when(loggedInUserDetail.email())
                .thenReturn(toEmail);

        EmailProducer emailProducer = new QuizEmailProducerStrategy(authenticationServiceClient, null, null, null);

        assertEquals(toEmail, emailProducer.to());
    }

    @Test
    public void subjectNullTest() {
        EmailProducer emailProducer = new QuizEmailProducerStrategy(authenticationServiceClient, null, null, null);

        assertThrows(EmailNotificationException.class, emailProducer::subject);
    }

    @Test
    public void bodyNullTest() {
        EmailProducer emailProducer = new QuizEmailProducerStrategy(authenticationServiceClient, null, null, null);

        assertThrows(EmailNotificationException.class, emailProducer::body);
    }
}