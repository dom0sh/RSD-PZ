package com.ua.moviestore.repository.mongo;

import com.ua.moviestore.domain.MovieReview;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MovieReviewRepository extends MongoRepository<MovieReview, String> {

    List<MovieReview> findByMovieIdOrderByCreatedAtDesc(Long movieId);

    List<MovieReview> findByRepliesAuthorOrderByCreatedAtDesc(String author);
}
