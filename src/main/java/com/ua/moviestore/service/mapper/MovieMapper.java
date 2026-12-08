package com.ua.moviestore.service.mapper;

import com.ua.moviestore.domain.Director;
import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public MovieCardDto toCard(Movie m) {
        return new MovieCardDto(m.getId(), m.getTitle(), directorName(m),
                m.getPrice(), m.getPosterUrl());
    }

    public MovieDetailDto toDetail(Movie m) {
        return new MovieDetailDto(m.getId(), m.getTitle(), directorName(m), m.getPrice(),
                m.getYear(), m.getPosterUrl(), m.getDescription(), m.getGenre());
    }

    public Movie toEntity(MovieRequest r) {
        Movie movie = new Movie();
        update(movie, r);
        return movie;
    }

    public void update(Movie movie, MovieRequest r) {
        movie.setTitle(r.title());
        movie.setDirector(r.director() == null || r.director().isBlank() ? null : new Director(r.director()));
        movie.setPrice(r.price());
        movie.setYear(r.year());
        movie.setPosterUrl(r.posterUrl());
        movie.setDescription(r.description());
        movie.setGenre(r.genre());
    }

    private String directorName(Movie m) {
        return m.getDirector() == null ? null : m.getDirector().getName();
    }
}
