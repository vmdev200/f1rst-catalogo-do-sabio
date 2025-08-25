package com.sabio.catalogo.resource;

import com.sabio.catalogo.application.commands.FetchAllBooksCommand;
import com.sabio.catalogo.application.commands.FetchBookByAuthorCommand;
import com.sabio.catalogo.application.commands.FetchBookByGenreCommand;
import com.sabio.catalogo.application.commands.FetchBookByIdCommand;
import com.sabio.catalogo.domain.entities.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookResourceUnitTest {

    @Mock private FetchAllBooksCommand fetchAllBooksCommand;
    @Mock private FetchBookByIdCommand fetchBookByIdCommand;
    @Mock private FetchBookByGenreCommand fetchBookByGenreCommand;
    @Mock private FetchBookByAuthorCommand fetchBookByAuthorCommand;

    @InjectMocks
    private BookResource resource;

    @Test
    @DisplayName("Test getAllBooks")
    void givenBooks_whenGetAllBooks_thenReturnOkAndList() {
        List<Book> books = List.of(
                new Book("Clean Code", "Robert C. Martin", "Nonfiction"),
                new Book("Beloved", "Toni Morrison", "Historical")
        );
        when(fetchAllBooksCommand.execute()).thenReturn(books);

        ResponseEntity<List<Book>> response = resource.getAllBooks();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsExactlyElementsOf(books);
        verify(fetchAllBooksCommand).execute();
        verifyNoMoreInteractions(fetchAllBooksCommand, fetchBookByIdCommand, fetchBookByGenreCommand, fetchBookByAuthorCommand);
    }

    @Test
    @DisplayName("Test getBookById")
    void givenExistingId_whenGetBookById_thenReturnOkAndBook() {
        Book book = new Book("Clean Code", "Robert C. Martin", "Nonfiction");
        when(fetchBookByIdCommand.execute(10L)).thenReturn(book);

        ResponseEntity<Book> response = resource.getBookById(10L);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isSameAs(book);
        verify(fetchBookByIdCommand).execute(10L);
        verifyNoMoreInteractions(fetchAllBooksCommand, fetchBookByIdCommand, fetchBookByGenreCommand, fetchBookByAuthorCommand);
    }

    @Test
    @DisplayName("Test getBookByGenre")
    void givenGenre_whenGetBookByGenre_thenReturnOkAndFilteredList() {
        List<Book> filtered = List.of(new Book("Clean Code", "Robert C. Martin", "Nonfiction"));
        when(fetchBookByGenreCommand.execute("Nonfiction")).thenReturn(filtered);

        ResponseEntity<List<Book>> response = resource.getBookByGenre("Nonfiction");

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsExactlyElementsOf(filtered);
        verify(fetchBookByGenreCommand).execute("Nonfiction");
        verifyNoMoreInteractions(fetchAllBooksCommand, fetchBookByIdCommand, fetchBookByGenreCommand, fetchBookByAuthorCommand);
    }

    @Test
    @DisplayName("Test getBookByAuthor")
    void givenAuthor_whenGetBookByAuthor_thenReturnOkAndFilteredList() {
        List<Book> filtered = List.of(new Book("Clean Code", "Robert C. Martin", "Nonfiction"));
        when(fetchBookByAuthorCommand.execute("Robert")).thenReturn(filtered);

        ResponseEntity<List<Book>> response = resource.getBookByAuthor("Robert");

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsExactlyElementsOf(filtered);
        verify(fetchBookByAuthorCommand).execute("Robert");
        verifyNoMoreInteractions(fetchAllBooksCommand, fetchBookByIdCommand, fetchBookByGenreCommand, fetchBookByAuthorCommand);
    }
}
