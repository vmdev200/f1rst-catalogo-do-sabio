package com.sabio.catalogo.config;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import com.sabio.catalogo.infraestructure.domain.OpenLibraryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class BookDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BookDataLoader.class);

    private static final int BOOKS_PER_GENRE = 25;

    private final PostgresBookRepository bookRepository;
    private final OpenLibraryGateway openLibraryGateway;

    private final boolean enabled;

    public BookDataLoader(PostgresBookRepository bookRepository,
                          OpenLibraryGateway openLibraryGateway,
                          @Value("${catalog.loader.enabled:true}") boolean enabled) {
        this.bookRepository = bookRepository;
        this.openLibraryGateway = openLibraryGateway;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            log.info("GenreSeedDataLoader desabilitado por configuração (catalog.loader.enabled=false).");
            return;
        }

        List<String> genres = predefinedGenres();

        for (String genre : genres) {
            try {
                seedGenre(genre);
            } catch (Exception ex) {
                log.error("Falha ao semear gênero '{}': {}", genre, ex.getMessage());
            }
        }
    }

    @Transactional
    protected void seedGenre(String genre) {
        List<Book> fetched = openLibraryGateway.fetchByGenre(genre, BOOKS_PER_GENRE);

        List<Book> booksToPersist = new ArrayList<>();
        for (Book book : fetched) {
            if (!bookRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCase(book.getTitle(), book.getAuthor())) {
                booksToPersist.add(book);
            }
        }

        bookRepository.saveAll(booksToPersist);
    }

    private List<String> predefinedGenres() {
        return Arrays.asList(
                "Fantasy",
                "Science Fiction",
                "Romance",
                "Thriller",
                "Horror",
                "Historical",
                "Nonfiction",
                "Biography",
                "Philosophy",
                "Poetry",
                "Children",
                "Graphic Novel",
                "Classics",
                "Adventure",
                "Humor",
                "Drama"
        );
    }
}
