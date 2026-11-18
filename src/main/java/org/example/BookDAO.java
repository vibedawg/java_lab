package org.example;

import java.sql.*;

public class BookDAO {

    // CREATE
    public void addBook(String title, int authorId, int year, int copies) {
        String sql = "INSERT INTO books (title, author_id, year, copies) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setInt(2, authorId);
            ps.setInt(3, year);
            ps.setInt(4, copies);
            ps.executeUpdate();
            System.out.println("Кітап қосылды.");
        } catch (SQLException e) {
            System.out.println("Қате: " + e.getMessage());
        }
    }

    // READ: все книги
    public void showAll() {
        String sql = "SELECT b.id, b.title, a.full_name, b.year, b.copies " +
                "FROM books b JOIN authors a ON b.author_id = a.id ORDER BY b.id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            printRows(rs);
        } catch (SQLException e) {
            System.out.println("Қате: " + e.getMessage());
        }
    }

    // READ: поиск по названию
    public void searchByTitle(String text) {
        String sql = "SELECT b.id, b.title, a.full_name, b.year, b.copies " +
                "FROM books b JOIN authors a ON b.author_id = a.id " +
                "WHERE b.title ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + text + "%");
            try (ResultSet rs = ps.executeQuery()) {
                printRows(rs);
            }
        } catch (SQLException e) {
            System.out.println("Қате: " + e.getMessage());
        }
    }

    // UPDATE
    public void updateCopies(int id, int copies) {
        String sql = "UPDATE books SET copies = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copies);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Жаңартылды." : "Мұндай ID жоқ.");
        } catch (SQLException e) {
            System.out.println("Қате: " + e.getMessage());
        }
    }

    // DELETE
    public void deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Жойылды." : "Мұндай ID жоқ.");
        } catch (SQLException e) {
            System.out.println("Қате: " + e.getMessage());
        }
    }

    private void printRows(ResultSet rs) throws SQLException {
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("%d | %s | %s | %d | %d дана%n",
                    rs.getInt("id"), rs.getString("title"), rs.getString("full_name"),
                    rs.getInt("year"), rs.getInt("copies"));
        }
        if (!found) System.out.println("Ештеңе табылмады.");
    }
}
