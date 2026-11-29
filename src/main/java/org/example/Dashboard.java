package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Негізгі терезе: бүйірлік мәзір + кітаптар беті + ComponentsPanel беті.
 * Мұнда тек интерфейс және батырма оқиғалары қалды; CRUD логикасы Controller-де.
 */
public class Dashboard extends JFrame {

    private static final String PAGE_BOOKS = "books";
    private static final String PAGE_COMPONENTS = "components";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Атауы", "Автор", "Жылы", "Дана саны"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);

    private final JButton booksMenuBtn = new JButton("Кітаптар");
    private final JButton componentsMenuBtn = new JButton("Компоненттер");

    private final Controller controller;

    public Dashboard() {
        setTitle("Кітапхана — кітаптарды басқару");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        controller = new Controller(new BookDAO(), model, this);

        add(buildSidebar(), BorderLayout.WEST);
        content.add(buildBooksPage(), PAGE_BOOKS);
        content.add(new ComponentsPanel(), PAGE_COMPONENTS);
        add(content, BorderLayout.CENTER);

        controller.load();
    }

    // ---------- Бүйірлік мәзір ----------
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        AppStyle.styleSidebar(side);
        side.setPreferredSize(new Dimension(200, 0));

        JLabel logo = new JLabel("Кітапхана");
        logo.setFont(AppStyle.FONT_TITLE);
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 12));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);

        for (JButton b : new JButton[]{booksMenuBtn, componentsMenuBtn}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            side.add(b);
        }
        booksMenuBtn.addActionListener(e -> showPage(PAGE_BOOKS));
        componentsMenuBtn.addActionListener(e -> showPage(PAGE_COMPONENTS));
        showPage(PAGE_BOOKS);
        return side;
    }

    private void showPage(String page) {
        cardLayout.show(content, page);
        AppStyle.styleSidebarButton(booksMenuBtn, PAGE_BOOKS.equals(page));
        AppStyle.styleSidebarButton(componentsMenuBtn, PAGE_COMPONENTS.equals(page));
    }

    // ---------- Кітаптар беті ----------
    private JPanel buildBooksPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        AppStyle.stylePage(page);

        JLabel title = new JLabel("Кітаптар тізімі");
        AppStyle.styleTitle(title);

        JButton searchBtn = new JButton("Іздеу");
        AppStyle.styleButton(searchBtn);
        AppStyle.styleTextField(searchField);
        JLabel searchLabel = new JLabel("Атауы:");
        AppStyle.styleLabel(searchLabel);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(searchPanel, BorderLayout.SOUTH);
        page.add(north, BorderLayout.NORTH);

        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        page.add(scroll, BorderLayout.CENTER);

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        AppStyle.styleButton(addBtn, AppStyle.SUCCESS);
        AppStyle.styleButton(editBtn);
        AppStyle.styleButton(deleteBtn, AppStyle.DANGER);
        AppStyle.styleButton(refreshBtn, AppStyle.TEXT_LIGHT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);
        page.add(buttons, BorderLayout.SOUTH);

        // Тек оқиғаларды өңдеу: барлық логика Controller-де
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> controller.delete(table.getSelectedRow()));
        refreshBtn.addActionListener(e -> { searchField.setText(""); controller.reset(); });
        searchBtn.addActionListener(e -> controller.search(searchField.getText()));
        searchField.addActionListener(e -> controller.search(searchField.getText()));
        return page;
    }

    private void onAdd() {
        Book b = showForm(null);
        if (b != null) controller.add(b);
    }

    private void onEdit() {
        Book existing = controller.getBookAt(table.getSelectedRow());
        if (existing == null) {
            controller.showSelectBookError();
            return;
        }
        Book b = showForm(existing);
        if (b != null) controller.edit(b);
    }

    // ---------- Қосу/өзгерту формасы (тек интерфейс) ----------
    private Book showForm(Book existing) {
        List<Author> authors = controller.loadAuthors();
        if (authors.isEmpty()) return null;

        JTextField titleField = new JTextField(existing == null ? "" : existing.getTitle(), 20);
        JComboBox<Author> authorBox = new JComboBox<>(authors.toArray(new Author[0]));
        JTextField yearField = new JTextField(existing == null ? "" : String.valueOf(existing.getYear()));
        JTextField copiesField = new JTextField(existing == null ? "" : String.valueOf(existing.getCopies()));
        if (existing != null) {
            for (Author a : authors) {
                if (a.getId() == existing.getAuthorId()) authorBox.setSelectedItem(a);
            }
        }
        AppStyle.styleTextField(titleField);
        AppStyle.styleComboBox(authorBox);
        AppStyle.styleTextField(yearField);
        AppStyle.styleTextField(copiesField);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(AppStyle.CARD);
        String[] labels = {"Атауы:", "Автор:", "Жылы:", "Дана саны:"};
        JComponent[] fields = {titleField, authorBox, yearField, copiesField};
        for (int i = 0; i < labels.length; i++) {
            JLabel l = new JLabel(labels[i]);
            AppStyle.styleLabel(l);
            form.add(l);
            form.add(fields[i]);
        }

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, form,
                    existing == null ? "Жаңа кітап" : "Кітапты өзгерту",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return null;

            Book b = controller.validate(existing == null ? 0 : existing.getId(),
                    titleField.getText(), (Author) authorBox.getSelectedItem(),
                    yearField.getText(), copiesField.getText());
            if (b != null) return b;
        }
    }
}