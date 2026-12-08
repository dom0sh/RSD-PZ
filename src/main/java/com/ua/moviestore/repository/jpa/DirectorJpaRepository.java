package com.ua.moviestore.repository.jpa;

import com.ua.moviestore.domain.Director;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.Optional;

public interface DirectorJpaRepository extends JpaRepository<Director, Long> {

    @QueryHints(@QueryHint(name = "org.hibernate.flushMode", value = "COMMIT"))
    Optional<Director> findByName(String name);
}
