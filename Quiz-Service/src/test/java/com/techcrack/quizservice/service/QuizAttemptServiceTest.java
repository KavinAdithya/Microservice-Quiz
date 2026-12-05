package com.techcrack.quizservice.service;

import com.techcrack.quizservice.entity.Quiz;
import com.techcrack.quizservice.exception.InvalidAuthenticationServiceResultException;
import com.techcrack.quizservice.exception.QuizAttemptException;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.model.quiz.context.QuizAttemptDetails;
import com.techcrack.quizservice.model.user.LoggedInUserDetail;
import com.techcrack.quizservice.repository.QuizAttemptRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceTest {
    @Mock
    private QuizAttemptRepository repository;
    @Mock
    private AuthenticationServiceClient authClient;
    @InjectMocks
    private QuizAttemptService quizAttemptService;

    @Test
    public void saveQuizAttemptTest() {

        final Quiz quiz = mock(Quiz.class);

        assertFalse(quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails(null, 2, 1, 1)));
        assertFalse(quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails( quiz, -1, 1, 1)));
        assertFalse(quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails( quiz, 1, -1, 1)));
        assertFalse(quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails( quiz, 1, 1, -1)));
        assertFalse(quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails( quiz, 1, 2, -1)));

        verifyNoInteractions(repository);
    }

    @Test
    public void getAllCurrentUserQuizAttempts_With_No_User_Data_Test() {
        when(authClient.getCurrentUser())
                .thenReturn(ResponseEntity.ok(null));

        assertThrows(InvalidAuthenticationServiceResultException.class, () -> quizAttemptService.getAllCurrentUserQuizAttempts());
    }

    @Test
    public void getAllCurrentUserQuizAttempt_With_Invalid_UserId_Test() {
        final LoggedInUserDetail loggedInUserDetail = mock(LoggedInUserDetail.class);

        when(authClient.getCurrentUser())
                .thenReturn(ResponseEntity.ok(loggedInUserDetail));
        when(loggedInUserDetail.userId())
                .thenReturn(-1L);

        assertThrows(InvalidAuthenticationServiceResultException.class, () -> quizAttemptService.getAllCurrentUserQuizAttempts());
    }

    @Test
    public void getAllCurrentUserQuizAttempt_With_Null_Return_By_Repository_To_Fetch_All_Quiz_Attempts() {
        final LoggedInUserDetail loggedInUserDetail = mock(LoggedInUserDetail.class);

        when(authClient.getCurrentUser())
                .thenReturn(ResponseEntity.ok(loggedInUserDetail));
        when(loggedInUserDetail.userId())
                .thenReturn(1L);
        when(repository.findByUserId(1L))
                .thenReturn(null);

        assertThrows(QuizAttemptException.class, () -> quizAttemptService.getAllCurrentUserQuizAttempts());
    }
}