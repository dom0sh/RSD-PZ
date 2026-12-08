package com.ua.moviestore.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MovieReviewRequest(
        @NotBlank String author,
        @NotBlank String text,
        @NotNull @Min(1) @Max(10) Integer score,
        boolean spoiler
) {
}
