package com.sabio.catalogo.application.commands;

import com.sabio.catalogo.domain.entities.Book;
import com.sabio.catalogo.domain.exceptions.ResourceNotFoundException;
import com.sabio.catalogo.infraestructure.PostgresBookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FetchBookByIdCommandTest {

    @Mock
    private PostgresBookRepository repository;

    @InjectMocks
    private FetchBookByIdCommand command;

    @Test
    @DisplayName("Test execute success")
    void execute_shouldReturnBook_whenExists() {
        Book b = new Book("Clean Code", "Robert C. Martin", "Nonfiction");
        when(repository.findById(42L)).thenReturn(Optional.of(b));

        Book out = command.execute(42L);

        assertThat(out).isSameAs(b);
        verify(repository).findById(42L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("Test execute error")
    void execute_shouldThrow_whenNotExists() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> command.execute(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(repository).findById(99L);
        verifyNoMoreInteractions(repository);
    }
}
