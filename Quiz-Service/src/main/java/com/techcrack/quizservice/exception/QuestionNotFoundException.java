package com.techcrack.quizservice.exception;

public class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(String message) { super(message); }
}
