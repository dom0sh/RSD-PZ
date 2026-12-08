package com.ua.moviestore.service;

import com.ua.moviestore.domain.MovieReview;
import com.ua.moviestore.domain.Reply;
import com.ua.moviestore.exception.MovieNotFoundException;
import com.ua.moviestore.exception.MovieReviewNotFoundException;
import com.ua.moviestore.repository.MovieRepository;
import com.ua.moviestore.repository.mongo.MovieReviewRepository;
import com.ua.moviestore.web.dto.MovieReviewDto;
import com.ua.moviestore.web.dto.MovieReviewRequest;
import com.ua.moviestore.web.dto.ReplyDto;
import com.ua.moviestore.web.dto.ReplyRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class MovieReviewServiceImpl implements MovieReviewService {

    private final MovieReviewRepository reviews;
    private final MovieRepository movies;

    public MovieReviewServiceImpl(MovieReviewRepository reviews, MovieRepository movies) {
        this.reviews = reviews;
        this.movies = movies;
    }

    @Override
    public List<MovieReviewDto> findForMovie(Long movieId) {
        return reviews.findByMovieIdOrderByCreatedAtDesc(movieId).stream()
                .map(MovieReviewServiceImpl::toDto)
                .toList();
    }

    @Override
    public MovieReviewDto add(Long movieId, MovieReviewRequest request) {
        if (!movies.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        MovieReview review = new MovieReview(null, movieId, request.author(), request.text(),
                request.score(), request.spoiler(), Instant.now());
        return toDto(reviews.save(review));
    }

    @Override
    public void delete(String reviewId) {
        if (!reviews.existsById(reviewId)) {
            throw new MovieReviewNotFoundException(reviewId);
        }
        reviews.deleteById(reviewId);
    }

    @Override
    public MovieReviewDto addReply(String reviewId, ReplyRequest request) {
        MovieReview review = reviews.findById(reviewId)
                .orElseThrow(() -> new MovieReviewNotFoundException(reviewId));
        review.getReplies().add(new Reply(request.author(), request.text(), Instant.now()));
        return toDto(reviews.save(review));
    }

    @Override
    public List<MovieReviewDto> findByReplyAuthor(String author) {
        return reviews.findByRepliesAuthorOrderByCreatedAtDesc(author).stream()
                .map(MovieReviewServiceImpl::toDto)
                .toList();
    }

    private static MovieReviewDto toDto(MovieReview r) {
        List<ReplyDto> replies = r.getReplies().stream()
                .map(x -> new ReplyDto(x.getAuthor(), x.getText(), x.getCreatedAt()))
                .toList();
        return new MovieReviewDto(r.getId(), r.getMovieId(), r.getAuthor(), r.getText(),
                r.getScore(), r.isSpoiler(), r.getCreatedAt(), replies);
    }
}
