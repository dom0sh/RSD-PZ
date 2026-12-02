package com.ua.moviestore.repository.jpa;

import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.repository.MovieRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaMovieRepositoryAdapter implements MovieRepository {

    private final MovieJpaRepository jpa;

    public JpaMovieRepositoryAdapter(MovieJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Movie> findAll() {
        return jpa.findAll();
    }

    @Override
    public Page<Movie> findPage(String genre, Pageable pageable) {
        if (genre == null) {
            return jpa.findAll(pageable);
        }
        return jpa.findByGenreIgnoreCase(genre, pageable);
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Movie save(Movie movie) {
        return jpa.save(movie);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    @Override
    public List<Movie> findDiscounted() {
        return jpa.findDiscountedView();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return jpa.countByGenreFunction(genre);
    }
}
