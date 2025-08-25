package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.exceptions.ResourceNotFoundException;
import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class FetchBookByIdCommand {
    private final PostgresBookRepository bookRepository;

    public FetchBookByIdCommand(PostgresBookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable(value = "books:id", key = "#bookId")
    public Book execute(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }
}
