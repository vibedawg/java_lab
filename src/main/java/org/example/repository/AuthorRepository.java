package org.example.repository;

import org.example.model.Author;

import java.sql.SQLException;
import java.util.List;

public interface AuthorRepository {
    List<Author> findAll() throws SQLException;
    void insert(Author a) throws SQLException;
    void update(Author a) throws SQLException;
    void remove(int id) throws SQLException;
}
