package com.ua.moviestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.moviestore.exception.MovieNotFoundException;
import com.ua.moviestore.service.MovieService;
import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovieService movieService;

    private MovieDetailDto sampleDetail() {
        return new MovieDetailDto(1L, "Матриця", "Вачовські", new BigDecimal("179.00"), 1999,
                "/posters/matrix.jpg", "Опис", "Фантастика", 8.7);
    }

    private String sampleRequestJson() throws Exception {
        return objectMapper.writeValueAsString(new MovieRequest("Матриця", "Вачовські",
                new BigDecimal("179.00"), 1999, null, "Опис", "Фантастика", 8.7));
    }

    @Test
    void list_returns200WithCards() throws Exception {
        when(movieService.findAll(null)).thenReturn(List.of(
                new MovieCardDto(1L, "Матриця", "Вачовські", new BigDecimal("179.00"), 8.7, "/posters/matrix.jpg")));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Матриця"));
    }

    @Test
    void list_withMinRating_passesFilter() throws Exception {
        when(movieService.findAll(8.5)).thenReturn(List.of());

        mockMvc.perform(get("/api/movies").param("minRating", "8.5"))
                .andExpect(status().isOk());

        verify(movieService).findAll(8.5);
    }

    @Test
    void getOne_returns200WithDetail() throws Exception {
        when(movieService.findById(1L)).thenReturn(sampleDetail());

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.year").value(1999))
                .andExpect(jsonPath("$.genre").value("Фантастика"));
    }

    @Test
    void getOne_returns404WithErrorBody() throws Exception {
        when(movieService.findById(999L)).thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Фільм з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void create_returns201() throws Exception {
        when(movieService.create(any(MovieRequest.class))).thenReturn(sampleDetail());

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sampleRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Матриця"));
    }

    @Test
    void create_invalid_returns400WithDetails() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"title\": \"\", \"price\": -5 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(2)));

        verifyNoInteractions(movieService);
    }

    @Test
    void update_returns200() throws Exception {
        when(movieService.update(eq(1L), any(MovieRequest.class))).thenReturn(sampleDetail());

        mockMvc.perform(put("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sampleRequestJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(movieService.update(eq(999L), any(MovieRequest.class)))
                .thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(put("/api/movies/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sampleRequestJson()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());

        verify(movieService).delete(1L);
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new MovieNotFoundException(999L)).when(movieService).delete(999L);

        mockMvc.perform(delete("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Фільм з id=999 не знайдено"));
    }
}
