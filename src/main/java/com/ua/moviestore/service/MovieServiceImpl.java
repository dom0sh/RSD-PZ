package com.ua.moviestore.service;

import com.ua.moviestore.domain.Movie;
import com.ua.moviestore.exception.MovieNotFoundException;
import com.ua.moviestore.repository.MovieRepository;
import com.ua.moviestore.service.mapper.MovieMapper;
import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import com.ua.moviestore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieRepository repository;
    private final MovieMapper mapper;

    public MovieServiceImpl(MovieRepository repository, MovieMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<MovieCardDto> findAll() {
        return repository.findAll().stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<MovieCardDto> findPage(String genre, Pageable pageable) {
        String g = (genre == null || genre.isBlank()) ? null : genre;
        Page<Movie> page = repository.findPage(g, pageable);
        List<MovieCardDto> content = page.getContent().stream().map(mapper::toCard).toList();
        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public List<MovieCardDto> search(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(q).stream().map(mapper::toCard).toList();
    }

    @Override
    public MovieDetailDto findById(Long id) {
        return mapper.toDetail(getOrThrow(id));
    }

    @Override
    @Transactional
    public MovieDetailDto create(MovieRequest request) {
        return mapper.toDetail(repository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional
    public MovieDetailDto update(Long id, MovieRequest request) {
        Movie movie = getOrThrow(id);
        mapper.update(movie, request);
        return mapper.toDetail(repository.save(movie));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new MovieNotFoundException(id);
        }
    }

    @Override
    public List<MovieCardDto> findDiscounted() {
        return repository.findDiscounted().stream().map(mapper::toCard).toList();
    }

    @Override
    public long countByGenre(String genre) {
        return repository.countByGenreFunction(genre);
    }

    private Movie getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
    }
}
