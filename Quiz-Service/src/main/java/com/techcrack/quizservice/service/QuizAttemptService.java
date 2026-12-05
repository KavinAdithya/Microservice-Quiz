package com.techcrack.quizservice.service;

import com.techcrack.quizservice.entity.QuizAttempt;
import com.techcrack.quizservice.exception.InvalidAuthenticationServiceResultException;
import com.techcrack.quizservice.exception.QuizAttemptException;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.model.quiz.context.QuizAttemptDetailView;
import com.techcrack.quizservice.model.quiz.context.QuizAttemptDetails;
import com.techcrack.quizservice.model.user.LoggedInUserDetail;
import com.techcrack.quizservice.repository.QuizAttemptRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class QuizAttemptService {
    private final QuizAttemptRepository repository;

    private final AuthenticationServiceClient authClient;

    public QuizAttemptService(QuizAttemptRepository repository,
                              AuthenticationServiceClient authClient) {
        this.repository = repository;
        this.authClient = authClient;
    }

    public boolean createQuizAttemptFromAnswerSubmission(QuizAttemptDetails details) {
        if (validateQuizAttemptAnswerSubmission(details))
            return false;

        QuizAttempt quizAttempt = new QuizAttempt();

        quizAttempt.setQuiz(details.quiz());
        quizAttempt.setCorrectAnswer(details.correctAnswers());
        quizAttempt.setTotalQuestions(details.totalQuestions());
        quizAttempt.setUserId(details.userId());

        repository.save(quizAttempt);

        return true;
    }

    private boolean validateQuizAttemptAnswerSubmission(QuizAttemptDetails details) {
        return  details == null ||
                details.quiz() == null ||
                details.correctAnswers() < 0 ||
                details.totalQuestions() <= 0 ||
                details.userId() <= 0 ||
                details.totalQuestions() < details.correctAnswers();

    }

    public List<QuizAttemptDetailView> getAllCurrentUserQuizAttempts() {

        long currentUserId = getCurrentUserId();

        List<QuizAttempt> quizAttempts = repository
                                            .findByUserId(currentUserId);
        
        if (quizAttempts == null)
            throw new QuizAttemptException("Some think went wrong ");
        
        return quizAttempts
                .stream()
                .map(quizAttempt -> new QuizAttemptDetailView(
                       quizAttempt.getQuiz().getName(),
                       quizAttempt.getTotalQuestions(),
                       quizAttempt.getCorrectAnswer(),
                       quizAttempt.getTotalQuestions() - quizAttempt.getCorrectAnswer()
               ))
                .toList();
    }

    private long getCurrentUserId() {
        ResponseEntity<LoggedInUserDetail> loggedInUserDetailResponseEntity = authClient.getCurrentUser();

        if (loggedInUserDetailResponseEntity == null || loggedInUserDetailResponseEntity.getBody() == null)
            throw new InvalidAuthenticationServiceResultException("Invalid Response from authentication Service");

        long currentUserId = Objects.requireNonNull(loggedInUserDetailResponseEntity.getBody()).userId();

        if (currentUserId <= 0)
            throw new InvalidAuthenticationServiceResultException("Invalid User Id from Authentication Service");
        return currentUserId;
    }
}
