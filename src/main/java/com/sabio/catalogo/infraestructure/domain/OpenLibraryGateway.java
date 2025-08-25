package com.sabio.catalogo.infraestructure.domain;

import com.sabio.catalogo.domain.entities.Book;

import java.util.List;

public interface OpenLibraryGateway {
    List<Book> fetchByGenre(String genre, int limit);
}