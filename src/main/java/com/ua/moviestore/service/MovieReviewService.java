package com.ua.moviestore.service;

import com.ua.moviestore.web.dto.MovieReviewDto;
import com.ua.moviestore.web.dto.MovieReviewRequest;
import com.ua.moviestore.web.dto.ReplyRequest;

import java.util.List;

public interface MovieReviewService {
    List<MovieReviewDto> findForMovie(Long movieId);

    MovieReviewDto add(Long movieId, MovieReviewRequest request);

    void delete(String reviewId);

    MovieReviewDto addReply(String reviewId, ReplyRequest request);

    List<MovieReviewDto> findByReplyAuthor(String author);
}
