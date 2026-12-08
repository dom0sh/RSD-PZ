package com.ua.moviestore.repository;

import com.ua.moviestore.domain.Movie;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryMovieRepository implements MovieRepository {

    private final Map<Long, Movie> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Movie> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<Movie> findPage(String genre, Pageable pageable) {
        List<Movie> all = storage.values().stream()
                .filter(m -> genre == null || genre.equalsIgnoreCase(m.getGenre()))
                .sorted(Comparator.comparing(Movie::getId))
                .toList();
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    @Override
    public Movie save(Movie movie) {
        if (movie.getId() == null) {
            movie.setId(sequence.incrementAndGet());
        }
        storage.put(movie.getId(), movie);
        return movie;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
        sequence.set(0);
    }

    @Override
    public List<Movie> searchFullText(String q) {
        throw new UnsupportedOperationException("повнотекстовий пошук є лише в PostgreSQL");
    }

    @Override
    public List<Movie> findDiscounted() {
        throw new UnsupportedOperationException("view movies_discounted є лише в PostgreSQL");
    }

    @Override
    public long countByGenreFunction(String genre) {
        throw new UnsupportedOperationException("функція count_movies_by_genre є лише в PostgreSQL");
    }
}
