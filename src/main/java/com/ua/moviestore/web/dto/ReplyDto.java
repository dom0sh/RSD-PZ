package com.ua.moviestore.web.dto;

import java.time.Instant;

public record ReplyDto(String author, String text, Instant createdAt) {
}
