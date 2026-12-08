package com.ua.moviestore.repository;

import com.ua.moviestore.domain.Director;
import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.repository.jpa.DirectorJpaRepository;
import com.ua.moviestore.repository.jpa.MovieJpaRepository;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class MovieRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MovieJpaRepository repository;

    @Autowired
    private DirectorJpaRepository directors;

    @Autowired
    private TestEntityManager em;

    @BeforeEach
    void clean() {
        repository.deleteAll();
        directors.deleteAll();
        em.flush();
    }

    private Movie givenMovie(String title, String description, String genre, String price) {
        return em.persist(new Movie(null, title, null, new BigDecimal(price), 2000,
                null, description, genre));
    }

    private List<String> titles(List<Movie> movies) {
        return movies.stream().map(Movie::getTitle).toList();
    }

    @Test
    void page_returnsRequestedSize() {
        for (int i = 1; i <= 25; i++) {
            givenMovie("Фільм " + i, null, "Драма", String.valueOf(100 + i));
        }
        em.flush();

        Page<Movie> page = repository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void page_sortsByPriceDesc() {
        givenMovie("Дешевий", null, "Драма", "50.00");
        givenMovie("Дорогий", null, "Драма", "500.00");
        givenMovie("Середній", null, "Драма", "200.00");
        em.flush();

        Page<Movie> page = repository.findAll(PageRequest.of(0, 10, Sort.by("price").descending()));

        assertThat(titles(page.getContent())).containsExactly("Дорогий", "Середній", "Дешевий");
    }

    @Test
    void filter_byGenre_ignoresCase() {
        givenMovie("Драма 1", null, "Драма", "100.00");
        givenMovie("Драма 2", null, "Драма", "100.00");
        givenMovie("Фантастика 1", null, "Фантастика", "100.00");
        em.flush();

        Page<Movie> page = repository.findByGenreIgnoreCase("драма", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(titles(page.getContent())).containsExactlyInAnyOrder("Драма 1", "Драма 2");
    }

    @Test
    void search_findsByWord_notSubstring() {
        givenMovie("Матриця", "Хакер дізнається про симуляцію", "Фантастика", "100.00");
        em.flush();

        assertThat(titles(repository.searchFullText("матриця"))).containsExactly("Матриця");
        assertThat(titles(repository.searchFullText("хакер"))).containsExactly("Матриця");
        assertThat(repository.searchFullText("матр")).isEmpty();
    }

    @Test
    void search_severalWords_narrowResult() {
        givenMovie("Земля", "Німий фільм про українське село", "Драма", "100.00");
        givenMovie("Інший", "Звичайний фільм про місто", "Драма", "100.00");
        em.flush();

        assertThat(repository.searchFullText("фільм")).hasSize(2);
        assertThat(titles(repository.searchFullText("фільм село"))).containsExactly("Земля");
    }

    @Test
    void search_ranksMoreRelevantFirst() {
        givenMovie("Про місто", "Один раз згадано космос", "Драма", "100.00");
        givenMovie("Космос", "Космос, космос і ще раз космос", "Фантастика", "100.00");
        em.flush();

        List<Movie> found = repository.searchFullText("космос");

        assertThat(titles(found)).containsExactly("Космос", "Про місто");
    }

    @Test
    void search_seesUpdatedText_throughTrigger() {
        Movie movie = givenMovie("Дюна", "Фільм про пустельну планету", "Фантастика", "100.00");
        em.flush();

        movie.setDescription("Фільм про пустелю");
        em.flush();

        assertThat(repository.searchFullText("планету")).isEmpty();
        assertThat(titles(repository.searchFullText("пустелю"))).containsExactly("Дюна");
    }

    @Test
    void findAll_loadsDirectorTogether_entityGraph() {
        Director nolan = em.persist(new Director("Крістофер Нолан"));
        em.persist(new Movie(null, "Інтерстеллар", nolan, new BigDecimal("199.00"), 2014,
                null, null, "Фантастика"));
        em.flush();
        em.clear();

        Page<Movie> page = repository.findAll(PageRequest.of(0, 10));

        Movie loaded = page.getContent().get(0);
        assertThat(Hibernate.isInitialized(loaded.getDirector())).isTrue();
        assertThat(loaded.getDirector().getName()).isEqualTo("Крістофер Нолан");
    }
}
