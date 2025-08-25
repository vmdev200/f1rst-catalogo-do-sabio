package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FetchAllBooksCommand {
    private final PostgresBookRepository bookRepository;

    public FetchAllBooksCommand(PostgresBookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable("books:all")
    public List<Book> execute() {
        return bookRepository.findAll();
    }
}
