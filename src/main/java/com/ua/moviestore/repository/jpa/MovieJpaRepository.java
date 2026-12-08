package com.ua.moviestore.repository.jpa;

import com.ua.moviestore.domain.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovieJpaRepository extends JpaRepository<Movie, Long> {

    @Override
    @EntityGraph(attributePaths = {"director"})
    List<Movie> findAll();

    @Override
    @EntityGraph(attributePaths = {"director"})
    Page<Movie> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"director"})
    Page<Movie> findByGenreIgnoreCase(String genre, Pageable pageable);

    @Query(value = """
            SELECT * FROM movies
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Movie> searchFullText(@Param("q") String q);

    @Query(value = "SELECT * FROM movies_discounted ORDER BY price", nativeQuery = true)
    List<Movie> findDiscountedView();

    @Query(value = "SELECT count_movies_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
