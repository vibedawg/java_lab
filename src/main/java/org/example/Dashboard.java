package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dashboard extends JFrame {
    private final BookDAO dao = new BookDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField(20);
    private List<Book> current = new ArrayList<>();

    public Dashboard() {
        setTitle("Кітапхана — кітаптарды басқару");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Верх: заголовок + поиск
        JLabel title = new JLabel("Кітаптар тізімі", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        JButton searchBtn = new JButton("Іздеу");
        searchPanel.add(new JLabel("Атауы:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        JPanel north = new JPanel(new BorderLayout());
        north.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        north.add(title, BorderLayout.CENTER);
        north.add(searchPanel, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // Таблица
        model = new DefaultTableModel(new String[]{"ID", "Атауы", "Автор", "Жылы", "Дана саны"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scroll, BorderLayout.CENTER);

        // Кнопки
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        for (JButton b : new JButton[]{addBtn, editBtn, deleteBtn, refreshBtn}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 14));
            b.setPreferredSize(new Dimension(110, 34));
            buttons.add(b);
        }
        add(buttons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); });
        searchBtn.addActionListener(e -> loadData());
        searchField.addActionListener(e -> loadData());

        loadData();
    }

    private void loadData() {
        try {
            String text = searchField.getText().trim();
            current = text.isEmpty() ? dao.findAll() : dao.findByTitle(text);
            model.setRowCount(0);
            for (Book b : current) {
                model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthorName(), b.getYear(), b.getCopies()});
            }
        } catch (SQLException ex) {
            error("Деректерді жүктеу кезінде қате: " + ex.getMessage());
        }
    }

    private void onAdd() {
        Book b = showForm(null);
        if (b == null) return;
        try {
            dao.insert(b);
            loadData();
        } catch (SQLException ex) {
            error("Қосу кезінде қате: " + ex.getMessage());
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row == -1) { error("Алдымен кестеден кітапты таңдаңыз!"); return; }
        Book b = showForm(current.get(row));
        if (b == null) return;
        try {
            dao.update(b);
            loadData();
        } catch (SQLException ex) {
            error("Өзгерту кезінде қате: " + ex.getMessage());
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row == -1) { error("Алдымен кестеден кітапты таңдаңыз!"); return; }
        Book b = current.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "«" + b.getTitle() + "» кітабын жою керек пе?", "Растау", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.remove(b.getId());
            loadData();
        } catch (SQLException ex) {
            error("Жою кезінде қате: " + ex.getMessage());
        }
    }

    // Форма добавления/редактирования + валидация
    private Book showForm(Book existing) {
        List<Author> authors;
        try {
            authors = dao.findAuthors();
        } catch (SQLException ex) {
            error("Авторларды жүктеу кезінде қате: " + ex.getMessage());
            return null;
        }
        if (authors.isEmpty()) {
            error("Алдымен authors кестесіне автор қосыңыз!");
            return null;
        }

        JTextField titleField = new JTextField(existing == null ? "" : existing.getTitle(), 20);
        JComboBox<Author> authorBox = new JComboBox<>(authors.toArray(new Author[0]));
        JTextField yearField = new JTextField(existing == null ? "" : String.valueOf(existing.getYear()));
        JTextField copiesField = new JTextField(existing == null ? "" : String.valueOf(existing.getCopies()));
        if (existing != null) {
            for (Author a : authors) {
                if (a.getId() == existing.getAuthorId()) authorBox.setSelectedItem(a);
            }
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Атауы:"));      form.add(titleField);
        form.add(new JLabel("Автор:"));      form.add(authorBox);
        form.add(new JLabel("Жылы:"));       form.add(yearField);
        form.add(new JLabel("Дана саны:"));  form.add(copiesField);

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, form,
                    existing == null ? "Жаңа кітап" : "Кітапты өзгерту",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return null;

            String title = titleField.getText().trim();
            if (title.isEmpty()) { error("Атауы бос болмауы керек!"); continue; }

            int year, copies;
            try {
                year = Integer.parseInt(yearField.getText().trim());
                copies = Integer.parseInt(copiesField.getText().trim());
            } catch (NumberFormatException e) {
                error("Жылы мен дана саны сан болуы керек!"); continue;
            }
            if (year < 1 || year > 2100) { error("Жылы дұрыс емес!"); continue; }
            if (copies < 0) { error("Дана саны теріс болмауы керек!"); continue; }

            Author a = (Author) authorBox.getSelectedItem();
            return new Book(existing == null ? 0 : existing.getId(), title,
                    a.getId(), a.getFullName(), year, copies);
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Қате", JOptionPane.ERROR_MESSAGE);
    }
}