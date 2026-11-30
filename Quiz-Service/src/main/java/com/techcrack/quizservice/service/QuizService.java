package com.techcrack.quizservice.service;

import com.techcrack.quizservice.constant.SortingOrder;
import com.techcrack.quizservice.entity.Category;
import com.techcrack.quizservice.entity.Quiz;
import com.techcrack.quizservice.exception.*;
import com.techcrack.quizservice.feign.AuthenticationServiceClient;
import com.techcrack.quizservice.feign.QuestionServiceClient;
import com.techcrack.quizservice.kafka.NotificationProducer;
import com.techcrack.quizservice.model.question.QuestionDto;
import com.techcrack.quizservice.model.quiz.context.QuizAttemptDetails;
import com.techcrack.quizservice.model.quiz.request.QuizAnswerSubmissionRequest;
import com.techcrack.quizservice.model.quiz.request.QuizCreateRandomRequest;
import com.techcrack.quizservice.model.quiz.request.QuizCreateRequest;
import com.techcrack.quizservice.model.quiz.response.QuizQuestionResponse;
import com.techcrack.quizservice.model.quiz.response.QuizResultResponse;
import com.techcrack.quizservice.model.template.PaginationModel;
import com.techcrack.quizservice.notification.email.QuizEmailProducerStrategy;
import com.techcrack.quizservice.repository.QuizRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@AllArgsConstructor
public class QuizService {
    private final QuizRepository repository;

    private final QuizAttemptService quizAttemptService;

    private final QuestionServiceClient questionClient;
    private final AuthenticationServiceClient authClient;

    private final QuestionServiceRetryClient questionRetryClient;
    private final NotificationProducer produceNotification;


    public boolean createQuiz(QuizCreateRequest request) {
        ResponseEntity<List<QuestionDto>> response = questionClient.findAllQuestions();

        if (response == null)
            return false;

        List<QuestionDto> questions = response.getBody();

        if (questions == null)
            return false;

        List<Long> questionIds = Objects.requireNonNull(questions)
                .stream()
                .map(QuestionDto::id)
                .toList();

        save(request.quizName(), Category.UNKNOWN, questionIds);

        return true;
    }

    public boolean createQuizRandom(QuizCreateRandomRequest request) {
        if (request == null || request.category() == null ||request.category() == Category.UNKNOWN || request.questions() <= 0)
            return false;

        ResponseEntity<List<Long>> response = questionClient.getRandomQuestionsByCategory(request.category(), request.questions());

        if (response == null)
            return false;

        List<Long> questions = response.getBody();

        if (questions == null)
            return false;

        save(request.quizName(), request.category(), questions);

        return true;
    }

    public void save(String quizName, Category category, List<Long> questionIds) {
        Quiz quiz = new Quiz();
        quiz.setName(quizName);
        quiz.setQuestionIds(questionIds);
        quiz.setCategory(category);

        repository.save(quiz);
    }

    public List<Quiz> getAllQuizzes() {
        return repository.findAll();
    }

    public QuizQuestionResponse getRandomQuizByCategory(Category category, PaginationModel pagination) {

        if (category == null || category == Category.UNKNOWN)
            throw new InvalidCategoryException("Invalid category");

        if (pagination == null || pagination.size() <= 0 || pagination.page() <= 0 || pagination.direction() == null)
            throw new InvalidPaginationDetailException("Invalid Pagination Details");

        if (!Objects.equals(pagination.sortBy(), "id")) {
            throw new InvalidPaginationDetailException("Invalid Sorting column");
        }

        Sort sort = Objects.equals(pagination.direction(), SortingOrder.ASC) ?
                    Sort.by(pagination.sortBy()).ascending() :
                    Sort.by(pagination.sortBy()).descending();

        Quiz quiz = repository.getRandomQuizByCategory(category.name());

        if (quiz == null)
            throw new QuizNotFoundException("No Random quiz exists");

        List<Long> questionIds = quiz.getQuestionIds()
                                        .stream()
                                        .sorted()
                                        .skip(((long) pagination.page() - 1) * pagination.size())
                                        .limit(pagination.size())
                                        .toList();

        List<QuestionDto> questionDtos = questionRetryClient.getAllQuestions(questionIds);

        if (questionDtos == null)
            throw new QuestionNotFoundException("Question Not exists !!!");

        return new QuizQuestionResponse(quiz.getId(), quiz.getName(), category, questionDtos);
    }

    public QuizResultResponse submitAnswers(QuizAnswerSubmissionRequest submissionRequest) {
        if (submissionRequest == null || submissionRequest.answerSubmitRequests() == null || submissionRequest.quizId() <= 0)
            throw new InvalidAnswerSubmissionRequestDataException("Invalid Answer submission data");

        Quiz quiz = repository.findById(submissionRequest.quizId())
                .orElseThrow(() -> new RuntimeException("Invalid Quiz Id"));

        Long totalCorrectAnswers = questionRetryClient.findCorrectAnswerScore(submissionRequest);

        if (totalCorrectAnswers == null)
            throw new RuntimeException("Failed to evaluate quiz. try again");

        long currentUserId = Objects.requireNonNull(authClient.getCurrentUser().getBody()).userId();

        boolean isAttemptCreated = quizAttemptService.createQuizAttemptFromAnswerSubmission(new QuizAttemptDetails(quiz, quiz.getQuestionIds().size(), totalCorrectAnswers, currentUserId));

        if (!isAttemptCreated)
            throw new RuntimeException("Failed to create attempt");

        QuizResultResponse response = new QuizResultResponse(quiz.getQuestionIds().size(), totalCorrectAnswers, quiz.getQuestionIds().size() - totalCorrectAnswers);

        boolean isPublished = produceNotification.produceEmailNotification(new QuizEmailProducerStrategy(authClient, "Quiz Result !!!!", quiz, response));

        if (!isPublished)
            throw new EventPublishingFailedException("Notification has been produced");

        return response;
    }
}
