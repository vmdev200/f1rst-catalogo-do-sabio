package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class FetchBookByGenreCommand {
    private final PostgresBookRepository postgresBookRepository;

    public FetchBookByGenreCommand(PostgresBookRepository postgresBookRepository) {
        this.postgresBookRepository = postgresBookRepository;
    }

    @Cacheable(
            value = "books:genre",
            key = "T(org.springframework.util.StringUtils).trimAllWhitespace(#genre.toLowerCase())"
    )
    public List<Book> execute(String genre) {
        return postgresBookRepository.findByGenreIgnoreCase(genre);
    }
}
