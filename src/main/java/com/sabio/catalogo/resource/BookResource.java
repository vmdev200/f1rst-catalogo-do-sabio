package com.sabio.catalogo.resource;

import com.sabio.catalogo.application.commands.FetchAllBooksCommand;
import com.sabio.catalogo.application.commands.FetchBookByAuthorCommand;
import com.sabio.catalogo.application.commands.FetchBookByGenreCommand;
import com.sabio.catalogo.application.commands.FetchBookByIdCommand;
import com.sabio.catalogo.domain.entities.Book;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookResource {
    private final FetchAllBooksCommand fetchAllBooksCommand;
    private final FetchBookByIdCommand fetchBookByIdCommand;
    private final FetchBookByGenreCommand fetchBookByGenreCommand;
    private final FetchBookByAuthorCommand fetchBookByAuthorCommand;

    public BookResource(
            FetchAllBooksCommand fetchAllBooksCommand,
            FetchBookByIdCommand fetchBookByIdCommand,
            FetchBookByGenreCommand fetchBookByGenreCommand,
            FetchBookByAuthorCommand fetchBookByAuthorCommand
    ) {
        this.fetchAllBooksCommand = fetchAllBooksCommand;
        this.fetchBookByIdCommand = fetchBookByIdCommand;
        this.fetchBookByGenreCommand = fetchBookByGenreCommand;
        this.fetchBookByAuthorCommand = fetchBookByAuthorCommand;
    }

    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> bookList = fetchAllBooksCommand.execute();
        return ResponseEntity.ok(bookList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Book book = fetchBookByIdCommand.execute(id);
        return ResponseEntity.ok(book);
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Book>> getBookByGenre(@PathVariable String genre) {
        List<Book> filteredBookList = fetchBookByGenreCommand.execute(genre);
        return ResponseEntity.ok(filteredBookList);
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<List<Book>> getBookByAuthor(@PathVariable String author) {
        List<Book> filteredBookList = fetchBookByAuthorCommand.execute(author);
        return ResponseEntity.ok(filteredBookList);
    }
}
