package com.ua.moviestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.moviestore.AbstractIntegrationTest;
import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.domain.MovieReview;
import com.ua.moviestore.repository.MovieRepository;
import com.ua.moviestore.repository.mongo.MovieReviewRepository;
import com.ua.moviestore.web.dto.MovieReviewRequest;
import com.ua.moviestore.web.dto.ReplyRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.Random.class)
class MovieReviewApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieReviewRepository reviews;

    @Autowired
    private MovieRepository movies;

    @BeforeEach
    void clean() {
        reviews.deleteAll();
    }

    private Long givenMovie() {
        return movies.save(new Movie(null, "Тестовий фільм", null, new BigDecimal("100.00"),
                2000, null, null, "Драма")).getId();
    }

    private MovieReview givenReview(Long movieId, String author, Instant createdAt) {
        return reviews.save(new MovieReview(null, movieId, author, "Текст", 8, false, createdAt));
    }

    private String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void add_returns201_andIsListed() throws Exception {
        Long movieId = givenMovie();

        mockMvc.perform(post("/api/movies/{id}/reviews", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new MovieReviewRequest("Олена", "Чудовий фільм", 9, false))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.movieId").value(movieId))
                .andExpect(jsonPath("$.score").value(9))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        mockMvc.perform(get("/api/movies/{id}/reviews", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Олена"));
    }

    @Test
    void list_newestFirst_onlyForThisMovie() throws Exception {
        Long movieId = givenMovie();
        Long otherMovieId = givenMovie();
        givenReview(movieId, "Старий", Instant.parse("2026-01-01T10:00:00Z"));
        givenReview(movieId, "Новий", Instant.parse("2026-01-02T10:00:00Z"));
        givenReview(otherMovieId, "Чужий", Instant.parse("2026-01-03T10:00:00Z"));

        mockMvc.perform(get("/api/movies/{id}/reviews", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Новий"))
                .andExpect(jsonPath("$[1].author").value("Старий"));
    }

    @Test
    void add_toMissingMovie_returns404_andNotSaved() throws Exception {
        mockMvc.perform(post("/api/movies/{id}/reviews", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new MovieReviewRequest("Олена", "Текст", 7, false))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Фільм з id=999999 не знайдено"));

        assertThat(reviews.count()).isZero();
    }

    @Test
    void add_invalid_returns400() throws Exception {
        Long movieId = givenMovie();

        mockMvc.perform(post("/api/movies/{id}/reviews", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"author\": \"Олена\", \"text\": \"\", \"score\": 11 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(2));

        assertThat(reviews.count()).isZero();
    }

    @Test
    void delete_removesReview() throws Exception {
        MovieReview review = givenReview(givenMovie(), "Олена", Instant.now());

        mockMvc.perform(delete("/api/reviews/{id}", review.getId()))
                .andExpect(status().isNoContent());

        assertThat(reviews.existsById(review.getId())).isFalse();
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/reviews/{id}", "000000000000000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void reply_isStoredInsideReview() throws Exception {
        MovieReview review = givenReview(givenMovie(), "Олена", Instant.now());

        mockMvc.perform(post("/api/reviews/{id}/replies", review.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new ReplyRequest("Петро", "Згоден"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.replies.length()").value(1))
                .andExpect(jsonPath("$.replies[0].author").value("Петро"));

        assertThat(reviews.findById(review.getId()).orElseThrow().getReplies()).hasSize(1);
    }

    @Test
    void findByReplyAuthor_queriesNestedField() throws Exception {
        Long movieId = givenMovie();
        MovieReview withReply = givenReview(movieId, "Олена", Instant.now());
        givenReview(movieId, "Іван", Instant.now());

        mockMvc.perform(post("/api/reviews/{id}/replies", withReply.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new ReplyRequest("Петро", "Згоден"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/reviews").param("replyAuthor", "Петро"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Олена"));
    }
}
