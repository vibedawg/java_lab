package org.example.service;

import org.example.model.Author;
import org.example.model.Book;
import org.example.repository.BookRepository;

import java.sql.SQLException;
import java.util.*;

public class BookService {
    private final BookRepository repository;
    private final Map<Integer, Book> cache = new LinkedHashMap<>();

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> getAll() throws SQLException {
        List<Book> books = repository.findAll();
        cache.clear();
        for (Book b : books) {
            cache.put(b.getId(), b);
        }
        return books;
    }

    /** Таңдалған стратегия бойынша іздеу (Strategy паттерні). */
    public List<Book> search(String text, SearchStrategy strategy) throws SQLException {
        List<Book> result = new ArrayList<>();
        for (Book b : repository.findAll()) {
            if (strategy.matches(b, text)) {
                result.add(b);
            }
        }
        return result;
    }

    public List<Author> getAuthors() throws SQLException { return repository.findAuthors(); }
    public void add(Book b) throws SQLException { repository.insert(b); }
    public void edit(Book b) throws SQLException { repository.update(b); }
    public void remove(int id) throws SQLException { repository.remove(id); }

    /** Автор бойынша кітап саны (Map). */
    public Map<String, Integer> countByAuthor() {
        Map<String, Integer> result = new TreeMap<>();
        for (Book b : cache.values()) {
            result.merge(b.getAuthorName(), 1, Integer::sum);
        }
        return result;
    }

    /** Кітаптардың шыққан жылдары, қайталанбайды (Set). */
    public Set<Integer> getYears() {
        Set<Integer> years = new TreeSet<>();
        for (Book b : cache.values()) {
            years.add(b.getYear());
        }
        return years;
    }

    /** Дана саны 0 кітаптар. Фондық ағыннан шақырылады, сондықтан cache-ті қолданбайды. */
    public List<Book> findOutOfStock() throws SQLException {
        List<Book> result = new ArrayList<>();
        for (Book b : repository.findAll()) {
            if (b.getCopies() == 0) {
                result.add(b);
            }
        }
        return result;
    }
}