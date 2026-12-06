package org.example.service;

import org.example.model.Book;

public class TitleSearchStrategy implements SearchStrategy {
    @Override
    public boolean matches(Book book, String query) {
        return book.getTitle().toLowerCase().contains(query.toLowerCase());
    }

    @Override
    public String getName() {
        return "Атауы бойынша";
    }

    @Override
    public String toString() {
        return getName();
    }
}
