package com.ua.moviestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.moviestore.AbstractIntegrationTest;
import com.ua.moviestore.domain.Director;
import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.repository.MovieRepository;
import com.ua.moviestore.web.dto.MovieRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MovieApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository repository;

    @BeforeEach
    void clearDb() {
        repository.deleteAll();
    }

    private Movie givenMovie(String title, String genre, String price) {
        return repository.save(new Movie(null, title, new Director("Режисер"), new BigDecimal(price),
                2000, null, null, genre));
    }

    private String json(MovieRequest request) throws Exception {
        return objectMapper.writeValueAsString(request);
    }

    @Test
    void create_thenGetById() throws Exception {
        MovieRequest request = new MovieRequest("Новий фільм", "Режисер", new BigDecimal("99.00"),
                2020, null, "опис", "Драма");

        String body = mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(get("/api/movies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новий фільм"))
                .andExpect(jsonPath("$.year").value(2020));
    }

    @Test
    void create_invalid_returns400() throws Exception {
        MovieRequest request = new MovieRequest("", null, new BigDecimal("-1"), null, null, null, null);

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_changesMovie() throws Exception {
        Movie movie = givenMovie("Старий", "Драма", "100.00");
        MovieRequest request = new MovieRequest("Оновлений", "Режисер", new BigDecimal("150.00"),
                2001, null, null, "Фантастика");

        mockMvc.perform(put("/api/movies/{id}", movie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Оновлений"))
                .andExpect(jsonPath("$.genre").value("Фантастика"));
    }

    @Test
    void delete_thenNotFound() throws Exception {
        Movie movie = givenMovie("На видалення", "Драма", "100.00");

        mockMvc.perform(delete("/api/movies/{id}", movie.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/movies/{id}", movie.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/movies/{id}", movie.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void list_returnsOnlyCreated() throws Exception {
        givenMovie("A", "Драма", "100.00");
        givenMovie("B", "Драма", "110.00");

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void page_returnsPageWithMetadata() throws Exception {
        for (int i = 1; i <= 25; i++) {
            givenMovie("Фільм " + i, "Драма", String.valueOf(100 + i));
        }

        mockMvc.perform(get("/api/movies/page").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get("/api/movies/page").param("page", "2").param("size", "10"))
                .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    void page_sortByPriceDesc() throws Exception {
        givenMovie("Дешевий", "Драма", "50.00");
        givenMovie("Дорогий", "Драма", "500.00");
        givenMovie("Середній", "Драма", "200.00");

        mockMvc.perform(get("/api/movies/page").param("sort", "price,desc"))
                .andExpect(jsonPath("$.content[0].title").value("Дорогий"))
                .andExpect(jsonPath("$.content[2].title").value("Дешевий"));
    }

    @Test
    void page_filterByGenre() throws Exception {
        givenMovie("Драма 1", "Драма", "100.00");
        givenMovie("Драма 2", "Драма", "100.00");
        givenMovie("Фантастика 1", "Фантастика", "100.00");

        mockMvc.perform(get("/api/movies/page").param("genre", "драма"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void discountedView_returnsCheapMovies() throws Exception {
        givenMovie("Дорогий", "Драма", "300.00");
        givenMovie("Дешевий", "Драма", "90.00");

        mockMvc.perform(get("/api/movies/discounted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Дешевий"));
    }

    @Test
    void countFunction_countsByGenre() throws Exception {
        givenMovie("A", "Драма", "100.00");
        givenMovie("B", "Драма", "100.00");
        givenMovie("C", "Фантастика", "100.00");

        mockMvc.perform(get("/api/movies/count").param("genre", "Драма"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(2));
    }

    @Test
    void update_withNewDirector_createsDirector() throws Exception {
        Movie movie = givenMovie("Дюна", "Фантастика", "210.00");
        MovieRequest request = new MovieRequest("Дюна", "Дені Вільньов", new BigDecimal("210.00"),
                2021, null, null, "Фантастика");

        mockMvc.perform(put("/api/movies/{id}", movie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.director").value("Дені Вільньов"));
    }

    @Test
    void search_findsByWordInDescription() throws Exception {
        repository.save(new Movie(null, "Земля", null, new BigDecimal("120.00"), 1930,
                null, "Німий фільм про українське село", "Драма"));
        givenMovie("Інший", "Драма", "100.00");

        mockMvc.perform(get("/api/movies/search").param("q", "фільм село"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Земля"));
    }
}
