package com.ua.moviestore.service.mapper;

import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public MovieCardDto toCard(Movie m) {
        return new MovieCardDto(m.getId(), m.getTitle(), m.getDirector(),
                m.getPrice(), m.getRating(), m.getPosterUrl());
    }

    public MovieDetailDto toDetail(Movie m) {
        return new MovieDetailDto(m.getId(), m.getTitle(), m.getDirector(), m.getPrice(),
                m.getYear(), m.getPosterUrl(), m.getDescription(), m.getGenre(), m.getRating());
    }

    public Movie toDomain(MovieRequest r) {
        return new Movie(null, r.title(), r.director(), r.price(), r.year(),
                r.posterUrl(), r.description(), r.genre(), r.rating());
    }
}
