package com.ua.moviestore.service;

import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.exception.MovieNotFoundException;
import com.ua.moviestore.repository.MovieRepository;
import com.ua.moviestore.service.mapper.MovieMapper;
import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MovieServiceImplTest {

    private final MovieRepository repository = mock(MovieRepository.class);
    private final MovieMapper mapper = new MovieMapper();
    private final MovieService service = new MovieServiceImpl(repository, mapper);

    private Movie sampleMovie() {
        return new Movie(1L, "Матриця", "Вачовські", new BigDecimal("179.00"), 1999,
                "/posters/matrix.jpg", "Опис", "Фантастика", 8.7);
    }

    private MovieRequest sampleRequest() {
        return new MovieRequest("Inception", "Nolan", new BigDecimal("189.00"), 2010,
                null, "Опис", "Sci-Fi", 8.8);
    }

    @Test
    void findAll_withoutFilter_mapsAllToCards() {
        when(repository.findAll()).thenReturn(List.of(sampleMovie()));

        List<MovieCardDto> cards = service.findAll(null);

        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).title()).isEqualTo("Матриця");
        verify(repository, never()).findByMinRating(any());
    }

    @Test
    void findAll_withMinRating_usesFilter() {
        when(repository.findByMinRating(8.5)).thenReturn(List.of(sampleMovie()));

        List<MovieCardDto> cards = service.findAll(8.5);

        assertThat(cards).hasSize(1);
        verify(repository).findByMinRating(8.5);
    }

    @Test
    void findById_existing_returnsDetail() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleMovie()));

        MovieDetailDto detail = service.findById(1L);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.genre()).isEqualTo("Фантастика");
        assertThat(detail.rating()).isEqualTo(8.7);
    }

    @Test
    void findById_missing_throws() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Фільм з id=999 не знайдено");
    }

    @Test
    void create_savesAndReturnsWithId() {
        when(repository.save(any(Movie.class))).thenAnswer(inv -> {
            Movie m = inv.getArgument(0);
            m.setId(6L);
            return m;
        });

        MovieDetailDto created = service.create(sampleRequest());

        assertThat(created.id()).isEqualTo(6L);
        assertThat(created.title()).isEqualTo("Inception");
        verify(repository).save(any(Movie.class));
    }

    @Test
    void update_existing_keepsId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleMovie()));
        when(repository.save(any(Movie.class))).thenAnswer(inv -> inv.getArgument(0));

        MovieDetailDto updated = service.update(1L, sampleRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.title()).isEqualTo("Inception");
    }

    @Test
    void update_missing_throws() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, sampleRequest()))
                .isInstanceOf(MovieNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existing_ok() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missing_throws() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(MovieNotFoundException.class);
    }
}
