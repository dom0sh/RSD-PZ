package com.ua.moviestore.web.dto;

import java.time.Instant;
import java.util.List;

public record MovieReviewDto(
        String id,
        Long movieId,
        String author,
        String text,
        int score,
        boolean spoiler,
        Instant createdAt,
        List<ReplyDto> replies
) {
}
