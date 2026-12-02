package com.ua.moviestore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MovieRequest(
        @NotBlank String title,
        String director,
        @NotNull @Positive BigDecimal price,
        Integer year,
        String posterUrl,
        String description,
        String genre,
        Double rating
) {
}
