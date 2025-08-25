package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FetchBookByAuthorCommand {
    private final PostgresBookRepository postgresBookRepository;

    public FetchBookByAuthorCommand(PostgresBookRepository postgresBookRepository) {
        this.postgresBookRepository = postgresBookRepository;
    }

    @Cacheable(
            value = "books:author",
            key = "T(org.springframework.util.StringUtils).trimAllWhitespace(#author.toLowerCase())"
    )
    public List<Book> execute(String author) {
        return postgresBookRepository.findByAuthorContainingIgnoreCase(author);
    }
}
