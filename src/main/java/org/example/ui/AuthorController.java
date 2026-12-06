package org.example.ui;

import org.example.model.Author;
import org.example.service.AuthorService;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthorController {
    private final AuthorService service;
    private final DefaultTableModel model;
    private final Component parent;

    private List<Author> current = new ArrayList<>();

    public AuthorController(AuthorService service, DefaultTableModel model, Component parent) {
        this.service = service;
        this.model = model;
        this.parent = parent;
    }

    /** Авторлар тізімін дерекқордан жүктеп, кестені жаңартады. */
    public void load() {
        try {
            current = service.getAll();
            model.setRowCount(0);
            for (Author a : current) {
                model.addRow(new Object[]{a.getId(), a.getFullName()});
            }
        } catch (SQLException e) {
            showError("Авторларды жүктеу кезінде қате: " + e.getMessage());
        }
    }

    /** Аты дұрыс па: бос емес және қайталанбайды. Қате болса, хабарлама көрсетеді. */
    public boolean validateName(String name, int excludeId) {
        if (name == null || name.trim().isEmpty()) {
            showError("Автордың аты бос болмауы керек!");
            return false;
        }
        try {
            if (service.nameExists(name.trim(), excludeId)) {
                showError("Мұндай автор бұрыннан бар!");
                return false;
            }
        } catch (SQLException e) {
            showError("Тексеру кезінде қате: " + e.getMessage());
            return false;
        }
        return true;
    }

    public void add(String name) {
        try {
            service.add(new Author(0, name.trim()));
            load();
        } catch (SQLException e) {
            showError("Қосу кезінде қате: " + e.getMessage());
        }
    }

    public void edit(int id, String name) {
        try {
            service.edit(new Author(id, name.trim()));
            load();
        } catch (SQLException e) {
            showError("Өзгерту кезінде қате: " + e.getMessage());
        }
    }

    public void delete(int row) {
        Author a = getAuthorAt(row);
        if (a == null) {
            showSelectError();
            return;
        }
        int ok = JOptionPane.showConfirmDialog(parent,
                "«" + a.getFullName() + "» авторын жою керек пе?", "Растау", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.remove(a.getId());
            load();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {   // foreign key violation
                showError("Бұл автордың кітаптары бар. Алдымен кітаптарын жойыңыз!");
            } else {
                showError("Жою кезінде қате: " + e.getMessage());
            }
        }
    }

    public Author getAuthorAt(int row) {
        return (row >= 0 && row < current.size()) ? current.get(row) : null;
    }

    public void showSelectError() {
        showError("Алдымен кестеден авторды таңдаңыз!");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Қате", JOptionPane.ERROR_MESSAGE);
    }
}