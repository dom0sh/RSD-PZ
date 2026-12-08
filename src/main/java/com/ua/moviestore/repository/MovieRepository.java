package com.ua.moviestore.repository;

import com.ua.moviestore.domain.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {
    List<Movie> findAll();

    Page<Movie> findPage(String genre, Pageable pageable);

    List<Movie> searchFullText(String q);

    Optional<Movie> findById(Long id);

    boolean existsById(Long id);

    Movie save(Movie movie);

    boolean deleteById(Long id);

    void deleteAll();

    List<Movie> findDiscounted();

    long countByGenreFunction(String genre);
}
