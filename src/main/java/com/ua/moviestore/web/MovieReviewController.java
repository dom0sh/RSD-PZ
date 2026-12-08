package com.ua.moviestore.web;

import com.ua.moviestore.service.MovieReviewService;
import com.ua.moviestore.web.dto.MovieReviewDto;
import com.ua.moviestore.web.dto.MovieReviewRequest;
import com.ua.moviestore.web.dto.ReplyRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MovieReviewController {

    private final MovieReviewService reviewService;

    public MovieReviewController(MovieReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/movies/{movieId}/reviews")
    public List<MovieReviewDto> list(@PathVariable Long movieId) {
        return reviewService.findForMovie(movieId);
    }

    @PostMapping("/movies/{movieId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public MovieReviewDto add(@PathVariable Long movieId, @Valid @RequestBody MovieReviewRequest request) {
        return reviewService.add(movieId, request);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reviews/{reviewId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public MovieReviewDto addReply(@PathVariable String reviewId, @Valid @RequestBody ReplyRequest request) {
        return reviewService.addReply(reviewId, request);
    }

    @GetMapping("/reviews")
    public List<MovieReviewDto> findByReplyAuthor(@RequestParam String replyAuthor) {
        return reviewService.findByReplyAuthor(replyAuthor);
    }
}
