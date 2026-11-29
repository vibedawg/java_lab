package org.example;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD логикасы. Dashboard енді дерекқормен тікелей жұмыс істемейді:
 * ол тек осы класстың әдістерін шақырады, ал Controller BookDAO арқылы SQL орындайды.
 */
public class Controller {
    private final BookDAO dao;
    private final DefaultTableModel model;
    private final Component parent;

    private List<Book> current = new ArrayList<>();
    private String filter = "";

    public Controller(BookDAO dao, DefaultTableModel model, Component parent) {
        this.dao = dao;
        this.model = model;
        this.parent = parent;
    }

    /** Дерекқордан тізімді жүктеп (ағымдағы іздеу сүзгісімен), кестені жаңартады. */
    public void load() {
        try {
            current = filter.isEmpty() ? dao.findAll() : dao.findByTitle(filter);
            model.setRowCount(0);
            for (Book b : current) {
                model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthorName(), b.getYear(), b.getCopies()});
            }
        } catch (SQLException e) {
            showError("Деректерді жүктеу кезінде қате: " + e.getMessage());
        }
    }

    /** Атауы бойынша іздеу (бос мәтін = барлық кітаптар). */
    public void search(String text) {
        filter = text == null ? "" : text.trim();
        load();
    }

    /** Іздеуді тазалап, толық тізімді жүктейді. */
    public void reset() {
        search("");
    }

    /** Жаңа кітап қосады. */
    public boolean add(Book b) {
        try {
            dao.insert(b);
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
            dao.update(b);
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
            dao.remove(b.getId());
            load();
            return true;
        } catch (SQLException e) {
            showError("Жою кезінде қате: " + e.getMessage());
            return false;
        }
    }

    // ---------- Dashboard-қа көмекші әдістер ----------

    public Book getBookAt(int row) {
        return (row >= 0 && row < current.size()) ? current.get(row) : null;
    }

    public List<Author> loadAuthors() {
        try {
            List<Author> authors = dao.findAuthors();
            if (authors.isEmpty()) showError("Алдымен authors кестесіне автор қосыңыз!");
            return authors;
        } catch (SQLException e) {
            showError("Авторларды жүктеу кезінде қате: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Форма деректерін тексеріп, дұрыс болса Book қайтарады, әйтпесе қате көрсетіп null қайтарады. */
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
