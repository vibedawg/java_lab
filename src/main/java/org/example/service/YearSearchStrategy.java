package org.example.service;

import org.example.model.Book;

public class YearSearchStrategy implements SearchStrategy {
    @Override
    public boolean matches(Book book, String query) {
        return String.valueOf(book.getYear()).contains(query.trim());
    }

    @Override
    public String getName() {
        return "Жылы бойынша";
    }

    @Override
    public String toString() {
        return getName();
    }
}
