package com.techcrack.quizservice.exception.jwt;

public class JwtTokenException extends RuntimeException {
    public JwtTokenException(String message) { super(message); }
}
