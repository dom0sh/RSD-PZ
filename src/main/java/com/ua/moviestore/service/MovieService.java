package com.ua.moviestore.service;

import com.ua.moviestore.web.dto.MovieCardDto;
import com.ua.moviestore.web.dto.MovieDetailDto;
import com.ua.moviestore.web.dto.MovieRequest;
import com.ua.moviestore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MovieService {
    List<MovieCardDto> findAll();

    PageDto<MovieCardDto> findPage(String genre, Pageable pageable);

    List<MovieCardDto> search(String q);

    MovieDetailDto findById(Long id);

    MovieDetailDto create(MovieRequest request);

    MovieDetailDto update(Long id, MovieRequest request);

    void delete(Long id);

    List<MovieCardDto> findDiscounted();

    long countByGenre(String genre);
}
