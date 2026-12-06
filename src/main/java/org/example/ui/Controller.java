package org.example.ui;

import org.example.model.Author;
import org.example.model.Book;
import org.example.service.BookService;
import org.example.service.SearchStrategy;
import org.example.service.TitleSearchStrategy;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Controller {
    private final BookService service;
    private final DefaultTableModel model;
    private final Component parent;

    private List<Book> current = new ArrayList<>();
    private String filter = "";
    private SearchStrategy strategy = new TitleSearchStrategy();

    public Controller(BookService service, DefaultTableModel model, Component parent) {
        this.service = service;
        this.model = model;
        this.parent = parent;
    }

    /** Дерекқордан тізімді жүктеп (ағымдағы іздеу сүзгісімен), кестені жаңартады. */
    public void load() {
        try {
            current = filter.isEmpty() ? service.getAll() : service.search(filter, strategy);
            model.setRowCount(0);
            for (Book b : current) {
                model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthorName(), b.getYear(), b.getCopies()});
            }
        } catch (SQLException e) {
            showError("Деректерді жүктеу кезінде қате: " + e.getMessage());
        }
    }

    /** Таңдалған стратегия бойынша іздеу (бос мәтін = барлық кітаптар). */
    public void search(String text, SearchStrategy strategy) {
        this.filter = text == null ? "" : text.trim();
        this.strategy = strategy;
        load();
    }

    /** Іздеуді тазалап, толық тізімді жүктейді. */
    public void reset() {
        filter = "";
        load();
    }

    /** Жаңа кітап қосады. */
    public boolean add(Book b) {
        try {
            service.add(b);
            load();
            return true;
        } catch (SQLException e) {
            showError("Қосу кезінде қате: " + e.getMessage());
            return false;
        }
    }

    /** Таңдалған кітаптың ақпаратын өзгертеді. */
    public boolean edit(Book b) {
        try {
            service.edit(b);
            load();
            return true;
        } catch (SQLException e) {
            showError("Өзгерту кезінде қате: " + e.getMessage());
            return false;
        }
    }

    /** Кестедегі таңдалған жолдағы кітапты жояды (растаудан кейін). */
    public boolean delete(int row) {
        Book b = getBookAt(row);
        if (b == null) {
            showSelectBookError();
            return false;
        }
        int ok = JOptionPane.showConfirmDialog(parent,
                "«" + b.getTitle() + "» кітабын жою керек пе?", "Растау", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return false;
        try {
            service.remove(b.getId());
            load();
            return true;
        } catch (SQLException e) {
            showError("Жою кезінде қате: " + e.getMessage());
            return false;
        }
    }

    /** Статистика: Map (автор бойынша кітап саны) және Set (жылдар). */
    public void showStatistics() {
        try {
            service.getAll();   // кэшті жаңарту
        } catch (SQLException e) {
            showError("Статистика жүктеу кезінде қате: " + e.getMessage());
            return;
        }
        StringBuilder sb = new StringBuilder("Автор бойынша кітап саны:\n");
        for (Map.Entry<String, Integer> entry : service.countByAuthor().entrySet()) {
            sb.append("  • ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        sb.append("\nШыққан жылдары: ").append(service.getYears());
        JOptionPane.showMessageDialog(parent, sb.toString(), "Статистика", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- Dashboard-қа көмекші әдістер ----------

    public Book getBookAt(int row) {
        return (row >= 0 && row < current.size()) ? current.get(row) : null;
    }

    public List<Author> loadAuthors() {
        try {
            List<Author> authors = service.getAuthors();
            if (authors.isEmpty()) showError("Алдымен authors кестесіне автор қосыңыз!");
            return authors;
        } catch (SQLException e) {
            showError("Авторларды жүктеу кезінде қате: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Book validate(int id, String title, Author author, String yearText, String copiesText) {
        if (title.trim().isEmpty()) { showError("Атауы бос болмауы керек!"); return null; }
        int year, copies;
        try {
            year = Integer.parseInt(yearText.trim());
            copies = Integer.parseInt(copiesText.trim());
        } catch (NumberFormatException e) {
            showError("Жылы мен дана саны сан болуы керек!");
            return null;
        }
        if (year < 1 || year > 2100) { showError("Жылы дұрыс емес!"); return null; }
        if (copies < 0) { showError("Дана саны теріс болмауы керек!"); return null; }
        return new Book(id, title.trim(), author.getId(), author.getFullName(), year, copies);
    }

    public void showSelectBookError() {
        showError("Алдымен кестеден кітапты таңдаңыз!");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Қате", JOptionPane.ERROR_MESSAGE);
    }
}