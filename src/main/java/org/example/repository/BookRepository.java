package org.example.repository;

import org.example.model.Author;
import org.example.model.Book;
import java.sql.SQLException;
import java.util.List;

public interface BookRepository {
    List<Book> findAll() throws SQLException;
    List<Book> findByTitle(String text) throws SQLException;
    List<Author> findAuthors() throws SQLException;
    void insert(Book b) throws SQLException;
    void update(Book b) throws SQLException;
    void remove(int id) throws SQLException;
}
