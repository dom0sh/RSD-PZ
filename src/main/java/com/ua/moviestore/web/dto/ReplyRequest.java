package com.ua.moviestore.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(@NotBlank String author, @NotBlank String text) {
}
