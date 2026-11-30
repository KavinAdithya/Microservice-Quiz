package com.techcrack.quizservice.service;

import com.techcrack.quizservice.constant.SortingOrder;
import com.techcrack.quizservice.entity.Category;
import com.techcrack.quizservice.entity.Quiz;
import com.techcrack.quizservice.exception.InvalidCategoryException;
import com.techcrack.quizservice.exception.InvalidPaginationDetailException;
import com.techcrack.quizservice.exception.QuestionNotFoundException;
import com.techcrack.quizservice.exception.QuizNotFoundException;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.feign.QuestionServiceClient;
import com.techcrack.quizservice.kafka.NotificationProducer;
import com.techcrack.quizservice.model.quiz.request.QuizCreateRandomRequest;
import com.techcrack.quizservice.model.quiz.request.QuizCreateRequest;
import com.techcrack.quizservice.model.quiz.response.QuizQuestionResponse;
import com.techcrack.quizservice.model.template.PaginationModel;
import com.techcrack.quizservice.repository.QuizRepository;
import org.antlr.stringtemplate.language.Cat;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository repository;
    @Mock
    private QuizAttemptService quizAttemptService;
    @Mock
    private QuestionServiceClient questionClient;
    @Mock
    private AuthenticationServiceClient authClient;
    @Mock
    private QuestionServiceRetryClient questionRetryClient;
    @Mock
    private NotificationProducer produceNotification;
    @InjectMocks
    private QuizService quizService;



    @Nested
    public class CreateQuizTest {

        @Test
        public void validationTestForRequest() {
            QuizCreateRandomRequest invalidQuestionRequest = new QuizCreateRandomRequest(Category.JAVA, "", -1);
            QuizCreateRandomRequest nullCategoryRequest = new QuizCreateRandomRequest(null, "", 1);
            QuizCreateRandomRequest unknownCategoryRequest = new QuizCreateRandomRequest(Category.UNKNOWN, "", 1);

            assertFalse(quizService.createQuizRandom(invalidQuestionRequest));
            assertFalse(quizService.createQuizRandom(nullCategoryRequest));
            assertFalse(quizService.createQuizRandom(unknownCategoryRequest));
        }


        @Test
        public void createQuizTest() {
            final Category category = Category.JAVA;
            final int questionNumber = 5;

            // Prepare
            when(questionClient.findAllQuestions())
                    .thenReturn(ResponseEntity.ok(new ArrayList<>()));
            when(questionClient.getRandomQuestionsByCategory(category, questionNumber))
                    .thenReturn(ResponseEntity.ok(new ArrayList<>()));

            when(repository.save(any(Quiz.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            boolean res = quizService.createQuiz(new QuizCreateRequest("New Quiz"));
            boolean randomResult = quizService.createQuizRandom(new QuizCreateRandomRequest(category, "New Quiz", questionNumber));

            assertTrue(res);
            assertTrue(randomResult);
        }

        @Test
        public void createQuizNullTest() {
            // Prepare
            when(questionClient.findAllQuestions())
                    .thenReturn(null);

            boolean res = quizService.createQuiz(new QuizCreateRequest("New Quiz"));
            boolean randomResult = quizService.createQuizRandom(new QuizCreateRandomRequest(Category.JAVA, "New Quiz", 2));

            assertFalse(res);
            assertFalse(randomResult);

            verifyNoInteractions(repository);
        }

        @Test
        public void createQuizQuestionsNullTest() {
            // Prepare
            when(questionClient.findAllQuestions())
                    .thenReturn(ResponseEntity.ok(null));


            boolean res = quizService.createQuiz(new QuizCreateRequest("New Quiz"));
            boolean randomResult = quizService.createQuizRandom(new QuizCreateRandomRequest(Category.JAVA, "New Quiz", 2));

            assertFalse(res);
            assertFalse(randomResult);

            verifyNoInteractions(repository);
        }
    }

    @Nested
    public class GetRandomQuizByCategoryTest {
        @Test
        public void requestDataValidationTest() {

            final PaginationModel dataWithModel = new PaginationModel(1, 2, "id", SortingOrder.ASC);

            InvalidCategoryException nullCategoryResult = assertThrows(InvalidCategoryException.class, () -> quizService.getRandomQuizByCategory(null, dataWithModel));
            assertEquals("Invalid category", nullCategoryResult.getMessage());

            InvalidCategoryException unknownCategoryResult = assertThrows(InvalidCategoryException.class, () -> quizService.getRandomQuizByCategory(Category.UNKNOWN, dataWithModel));
            assertEquals("Invalid category", unknownCategoryResult.getMessage());

            InvalidPaginationDetailException nullPaginationDetailResult = assertThrows(InvalidPaginationDetailException.class, () -> quizService.getRandomQuizByCategory(Category.JAVA, null));
            assertEquals("Invalid Pagination Details", nullPaginationDetailResult.getMessage());

            InvalidPaginationDetailException invalidSortFieldResult = assertThrows(InvalidPaginationDetailException.class, () -> quizService.getRandomQuizByCategory(Category.JAVA, new PaginationModel(1, 1, "name", SortingOrder.ASC)));
            assertEquals("Invalid Sorting column", invalidSortFieldResult.getMessage());

            verifyNoInteractions(repository);
            verifyNoInteractions(questionRetryClient);
        }

        @Test
        public void randomRuizSuccessTest() {
            final PaginationModel dataWithModel = new PaginationModel(1, 2, "id", SortingOrder.ASC);
            final Category category = Category.JAVA;
            final Quiz quiz = mock(Quiz.class);
            final String quizName = "Java Quiz";


            when(repository.getRandomQuizByCategory(category.name()))
                    .thenReturn(quiz);
            when(questionRetryClient.getAllQuestions(any()))
                    .thenReturn(List.of());
            when(quiz.getId())
                    .thenReturn(1L);
            when(quiz.getName())
                    .thenReturn(quizName);


            QuizQuestionResponse response = quizService.getRandomQuizByCategory(category, dataWithModel);

            assertEquals(new QuizQuestionResponse(1L, quizName, category, List.of()), response);
        }

        @Test
        public void nullQuizTest() {
            final PaginationModel dataWithModel = new PaginationModel(1, 2, "id", SortingOrder.ASC);
            final Category category = Category.JAVA;

            when(repository.getRandomQuizByCategory(category.name()))
                    .thenReturn(null);

            QuizNotFoundException quizNotFoundException = assertThrows(QuizNotFoundException.class, () -> quizService.getRandomQuizByCategory(category, dataWithModel));

            assertEquals("No Random quiz exists", quizNotFoundException.getMessage());

            verifyNoInteractions(questionRetryClient);
        }

        @Test
        public void nullQuestionTest() {
            final PaginationModel dataWithModel = new PaginationModel(1, 2, "id", SortingOrder.ASC);
            final Category category = Category.JAVA;
            final Quiz quiz = mock(Quiz.class);

            when(repository.getRandomQuizByCategory(category.name()))
                    .thenReturn(quiz);
            when(questionRetryClient.getAllQuestions(any()))
                    .thenReturn(null);

            QuestionNotFoundException questionNotFoundException = assertThrows(QuestionNotFoundException.class, () -> quizService.getRandomQuizByCategory(category, dataWithModel));

            assertEquals("Question Not exists !!!", questionNotFoundException.getMessage());
        }
    }
}