package com.sabio.catalogo.infraestructure;

import com.sabio.catalogo.domain.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostgresBookRepository extends JpaRepository<Book, Long> {
    List<Book> findAll();
    List<Book> findByGenreIgnoreCase(String genre);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCase(String title, String author);
}
