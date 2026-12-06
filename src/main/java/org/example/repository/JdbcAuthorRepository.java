package org.example.repository;

import org.example.config.DBConnection;
import org.example.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcAuthorRepository implements AuthorRepository {

    @Override
    public List<Author> findAll() throws SQLException {
        List<Author> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, full_name FROM authors ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Author(rs.getInt("id"), rs.getString("full_name")));
            }
        }
        return list;
    }

    @Override
    public void insert(Author a) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO authors (full_name) VALUES (?)")) {
            ps.setString(1, a.getFullName());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Author a) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE authors SET full_name = ? WHERE id = ?")) {
            ps.setString(1, a.getFullName());
            ps.setInt(2, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void remove(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM authors WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
