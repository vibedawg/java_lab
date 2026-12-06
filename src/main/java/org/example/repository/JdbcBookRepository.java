package org.example.repository;

import org.example.config.DBConnection;
import org.example.model.Author;
import org.example.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcBookRepository implements BookRepository {

    private static final String SELECT_BOOKS =
            "SELECT b.id, b.title, b.author_id, a.full_name, b.year, b.copies " +
                    "FROM books b JOIN authors a ON b.author_id = a.id ";

    @Override
    public List<Book> findAll() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BOOKS + "ORDER BY b.id");
             ResultSet rs = ps.executeQuery()) {
            return readBooks(rs);
        }
    }

    @Override
    public List<Book> findByTitle(String text) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     SELECT_BOOKS + "WHERE b.title ILIKE ? ORDER BY b.id")) {
            ps.setString(1, "%" + text + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return readBooks(rs);
            }
        }
    }

    @Override
    public List<Author> findAuthors() throws SQLException {
        List<Author> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, full_name FROM authors ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Author(rs.getInt("id"), rs.getString("full_name")));
            }
        }
        return list;
    }

    @Override
    public void insert(Book b) throws SQLException {
        String sql = "INSERT INTO books (title, author_id, year, copies) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setInt(2, b.getAuthorId());
            ps.setInt(3, b.getYear());
            ps.setInt(4, b.getCopies());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Book b) throws SQLException {
        String sql = "UPDATE books SET title = ?, author_id = ?, year = ?, copies = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setInt(2, b.getAuthorId());
            ps.setInt(3, b.getYear());
            ps.setInt(4, b.getCopies());
            ps.setInt(5, b.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void remove(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private List<Book> readBooks(ResultSet rs) throws SQLException {
        List<Book> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("author_id"),
                    rs.getString("full_name"), rs.getInt("year"), rs.getInt("copies")));
        }
        return list;
    }
}