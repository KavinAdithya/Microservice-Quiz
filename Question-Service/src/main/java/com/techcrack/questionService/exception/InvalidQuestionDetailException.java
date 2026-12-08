package com.techcrack.questionService.exception;

public class InvalidQuestionDetailException extends RuntimeException{
    public InvalidQuestionDetailException(String message) {
        super(message);
    }
}
