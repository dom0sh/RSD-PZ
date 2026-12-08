package com.ua.moviestore.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("movie_reviews")
public class MovieReview {
    @Id
    private String id;
    private Long movieId;
    private String author;
    private String text;
    private int score;
    private boolean spoiler;
    private Instant createdAt;
    private List<Reply> replies = new ArrayList<>();

    public MovieReview() {
    }

    public MovieReview(String id, Long movieId, String author, String text, int score,
                       boolean spoiler, Instant createdAt) {
        this.id = id;
        this.movieId = movieId;
        this.author = author;
        this.text = text;
        this.score = score;
        this.spoiler = spoiler;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isSpoiler() {
        return spoiler;
    }

    public void setSpoiler(boolean spoiler) {
        this.spoiler = spoiler;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<Reply> getReplies() {
        return replies;
    }

    public void setReplies(List<Reply> replies) {
        this.replies = replies;
    }
}
