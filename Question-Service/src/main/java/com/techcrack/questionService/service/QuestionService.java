package com.techcrack.questionService.service;

import com.techcrack.questionService.dto.QuestionAnswerSubmissionRequest;
import com.techcrack.questionService.dto.question.QuestionDto;
import com.techcrack.questionService.entity.Category;
import com.techcrack.questionService.entity.Question;
import com.techcrack.questionService.exception.AnswerSubmissionException;
import com.techcrack.questionService.exception.InvalidQuestionDetailException;
import com.techcrack.questionService.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    public List<Question> findAllQuestions() {
        return repository.findAll();
    }

    public Question findQuestionById(long questionId) {
        if (questionId <= 0)
            throw new InvalidQuestionDetailException("Question Id cannot be zero or negative.");

        return repository.findById(questionId)
                .orElseThrow(() -> new InvalidQuestionDetailException("Question Id doesn't associate with any question."));
    }

    public List<Long> getRandomQuestionsByCategory(Category category, int count) {

        return repository.getRandomQuestionsByCategory(category.name(), count);
    }

    public List<Question> findAllQuestionsById(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty())
            return List.of();
        return repository.getAllQuestionsById(questionIds);
    }

    public long submitAnswers(List<QuestionAnswerSubmissionRequest> submissionRequests) {
        if (submissionRequests == null || submissionRequests.isEmpty() || submissionRequests.stream().anyMatch(x -> x == null || x.answerOptionId() <= 0 || x.questionId() <= 0))
            throw new AnswerSubmissionException("Invalid answer submission details");

        Map<Long, QuestionAnswerSubmissionRequest> map = submissionRequests
                .stream()
                .collect(Collectors.toMap(QuestionAnswerSubmissionRequest::questionId, x -> x));

        return repository
                .findAll()
                .stream()
                .filter(question -> map.containsKey(question.getId()) && question.getCorrectOption().getId() == map.get(question.getId()).answerOptionId())
                .count();
    }
}
