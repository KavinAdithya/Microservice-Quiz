package com.techcrack.questionService.service;

import com.techcrack.questionService.dto.QuestionAnswerSubmissionRequest;
import com.techcrack.questionService.exception.AnswerSubmissionException;
import com.techcrack.questionService.exception.InvalidQuestionDetailException;
import com.techcrack.questionService.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private QuestionRepository repository;

    @InjectMocks
    private QuestionService service;

    @Test
    void findQuestionById_invalidQuestion_ExceptionThrows() {
        assertThrows(InvalidQuestionDetailException.class, () -> service.findQuestionById(-1));

        verifyNoInteractions(repository);
    }

    @Test
    void findAllQuestionsById_nullQuestionIds() {
        assertEquals(List.of(), service.findAllQuestionsById(null));
        verifyNoInteractions(repository);
    }

    @Test
    void findAllQuestionsById_emptyQuestionIds() {
        assertEquals(List.of(), service.findAllQuestionsById(List.of()));
        verifyNoInteractions(repository);
    }


    @Test
    void submitAnswers_invalidInputCase() {
        assertThrows(AnswerSubmissionException.class, () -> service.submitAnswers(List.of(new QuestionAnswerSubmissionRequest(-1, 0))));

        verifyNoInteractions(repository);
    }
}