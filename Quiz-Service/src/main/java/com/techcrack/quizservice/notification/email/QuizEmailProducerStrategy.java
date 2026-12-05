package com.techcrack.quizservice.notification.email;

import com.techcrack.quizservice.entity.Quiz;
import com.techcrack.quizservice.exception.notification.EmailNotificationException;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.notification.email.abstraction.EmailProducer;
import com.techcrack.quizservice.model.quiz.response.QuizResultResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class QuizEmailProducerStrategy implements EmailProducer {

    private final AuthenticationServiceClient authenticationServiceClient;
    private final String subject;
    private final Quiz quiz;
    private final QuizResultResponse response;

    @Override
    public String to() {
        if (authenticationServiceClient == null || authenticationServiceClient.getCurrentUser() == null || authenticationServiceClient.getCurrentUser().getBody() == null)
            throw new EmailNotificationException("Authentication Service failed to fetch to user email");

        return authenticationServiceClient.getCurrentUser().getBody().email();
    }

    @Override
    public String subject() {
        if (subject == null)
            throw new EmailNotificationException("Subject is missing for email");

        return subject;
    }

    @Override
    public String body() {
        if (quiz == null || response == null)
            throw new EmailNotificationException("Quiz or Quiz Result data is not present");

        return "Quiz Result" +
                "\nQuiz Name : " + quiz.getName() +
                "\nAttempt Result" +
                "\nTotal Questions : " + response.totalQuestions() +
                "\nCorrect Answers : " + response.correctAnswers() +
                "\nWrong Answers : " + response.wrongAnswers();
    }
}
