package com.techcrack.quizAuthService.exception;

public class DependencyMissedException extends RuntimeException {
    public DependencyMissedException(String message) {
        super(message);
    }
}
