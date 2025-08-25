package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FetchBookByGenreCommandTest {

    @Mock
    private PostgresBookRepository repository;

    @InjectMocks
    private FetchBookByGenreCommand command;

    @Test
    @DisplayName("Test execute")
    void execute_shouldFilterByGenre() {
        List<Book> data = List.of(new Book("Clean Code", "Robert C. Martin", "Nonfiction"));
        when(repository.findByGenreIgnoreCase("Nonfiction")).thenReturn(data);

        List<Book> out = command.execute("Nonfiction");

        assertThat(out).containsExactlyElementsOf(data);
        verify(repository).findByGenreIgnoreCase("Nonfiction");
        verifyNoMoreInteractions(repository);
    }
}
