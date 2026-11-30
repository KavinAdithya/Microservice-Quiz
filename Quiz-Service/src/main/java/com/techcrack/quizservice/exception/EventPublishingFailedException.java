package com.techcrack.quizservice.exception;

public class EventPublishingFailedException extends RuntimeException {
    public EventPublishingFailedException(String message) { super(message); }
}
