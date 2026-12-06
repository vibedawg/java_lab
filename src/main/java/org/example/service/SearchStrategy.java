package org.example.service;

import org.example.model.Book;

/** Іздеу стратегиясы: кітап сұраныс мәтініне сәйкес келе ме. */
public interface SearchStrategy {
    boolean matches(Book book, String query);

    String getName();
}
