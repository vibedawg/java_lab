package org.example.service;

import org.example.model.Book;

public class AuthorSearchStrategy implements SearchStrategy {
    @Override
    public boolean matches(Book book, String query) {
        return book.getAuthorName().toLowerCase().contains(query.toLowerCase());
    }

    @Override
    public String getName() {
        return "Автор бойынша";
    }

    @Override
    public String toString() {
        return getName();
    }
}
