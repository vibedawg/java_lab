package org.example.ui;

import org.example.repository.JdbcAuthorRepository;
import org.example.repository.JdbcBookRepository;
import org.example.model.Author;
import org.example.model.Book;
import org.example.service.AuthorSearchStrategy;
import org.example.service.AuthorService;
import org.example.service.BookService;
import org.example.service.LowStockMonitor;
import org.example.service.SearchStrategy;
import org.example.service.TitleSearchStrategy;
import org.example.service.YearSearchStrategy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class Dashboard extends JFrame {

    private static final String PAGE_BOOKS = "books";
    private static final String PAGE_AUTHORS = "authors";
    private static final String PAGE_COMPONENTS = "components";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Атауы", "Автор", "Жылы", "Дана саны"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
    private final JComboBox<SearchStrategy> strategyBox = new JComboBox<>(new SearchStrategy[]{
            new TitleSearchStrategy(), new AuthorSearchStrategy(), new YearSearchStrategy()});
    private final JLabel stockLabel = new JLabel("Қор тексерілуде...");

    private final JButton booksMenuBtn = new JButton("Кітаптар");
    private final JButton authorsMenuBtn = new JButton("Авторлар");
    private final JButton componentsMenuBtn = new JButton("Компоненттер");

    private final BookService service;
    private final Controller controller;
    private final AuthorsPanel authorsPanel;
    private LowStockMonitor monitor;

    public Dashboard() {
        setTitle("Кітапхана — кітаптарды басқару");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        service = new BookService(new JdbcBookRepository());
        controller = new Controller(service, model, this);
        authorsPanel = new AuthorsPanel(new AuthorService(new JdbcAuthorRepository()));

        add(buildSidebar(), BorderLayout.WEST);
        content.add(buildBooksPage(), PAGE_BOOKS);
        content.add(authorsPanel, PAGE_AUTHORS);
        content.add(new ComponentsPanel(), PAGE_COMPONENTS);
        add(content, BorderLayout.CENTER);

        controller.load();
        startStockMonitor();
    }

    // ---------- Фондық ағынды іске қосу ----------
    private void startStockMonitor() {
        monitor = new LowStockMonitor(service, 5000,
                books -> SwingUtilities.invokeLater(() -> showStock(books)),
                msg -> SwingUtilities.invokeLater(() -> stockLabel.setText(msg)));
        Thread thread = new Thread(monitor, "low-stock-monitor");
        thread.setDaemon(true);
        thread.start();
    }

    /** Swing компонентін тек EDT ағынында өзгертуге болады (invokeLater арқылы шақырылады). */
    private void showStock(List<Book> books) {
        if (books.isEmpty()) {
            stockLabel.setText("Барлық кітап қоймада бар.");
            return;
        }
        List<String> titles = new ArrayList<>();
        for (Book b : books) {
            titles.add(b.getTitle());
        }
        stockLabel.setText("Қоймада жоқ кітаптар (0 дана): " + String.join(", ", titles));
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

        for (JButton b : new JButton[]{booksMenuBtn, authorsMenuBtn, componentsMenuBtn}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            side.add(b);
        }
        booksMenuBtn.addActionListener(e -> { showPage(PAGE_BOOKS); controller.load(); });
        authorsMenuBtn.addActionListener(e -> { showPage(PAGE_AUTHORS); authorsPanel.reload(); });
        componentsMenuBtn.addActionListener(e -> showPage(PAGE_COMPONENTS));
        showPage(PAGE_BOOKS);
        return side;
    }

    private void showPage(String page) {
        cardLayout.show(content, page);
        AppStyle.styleSidebarButton(booksMenuBtn, PAGE_BOOKS.equals(page));
        AppStyle.styleSidebarButton(authorsMenuBtn, PAGE_AUTHORS.equals(page));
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
        AppStyle.styleComboBox(strategyBox);
        JLabel searchLabel = new JLabel("Іздеу:");
        AppStyle.styleLabel(searchLabel);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchLabel);
        searchPanel.add(strategyBox);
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
        JButton statsBtn = new JButton("Статистика");
        AppStyle.styleButton(addBtn, AppStyle.SUCCESS);
        AppStyle.styleButton(editBtn);
        AppStyle.styleButton(deleteBtn, AppStyle.DANGER);
        AppStyle.styleButton(refreshBtn, AppStyle.TEXT_LIGHT);
        AppStyle.styleButton(statsBtn);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);
        buttons.add(statsBtn);

        AppStyle.styleLabel(stockLabel);
        stockLabel.setForeground(new Color(0xC62828));

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(buttons, BorderLayout.NORTH);
        south.add(stockLabel, BorderLayout.SOUTH);
        page.add(south, BorderLayout.SOUTH);

        // Тек оқиғаларды өңдеу: барлық логика Controller-де
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> controller.delete(table.getSelectedRow()));
        refreshBtn.addActionListener(e -> { searchField.setText(""); controller.reset(); });
        searchBtn.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        statsBtn.addActionListener(e -> controller.showStatistics());
        return page;
    }

    private void onSearch() {
        controller.search(searchField.getText(), (SearchStrategy) strategyBox.getSelectedItem());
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