package com.ua.moviestore.exception;

public class MovieReviewNotFoundException extends RuntimeException {
    public MovieReviewNotFoundException(String id) {
        super("Відгук з id=" + id + " не знайдено");
    }
}
