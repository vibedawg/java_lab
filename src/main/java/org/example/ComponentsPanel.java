package org.example;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing компоненттері бар бет: JComboBox, JCheckBox, JRadioButton, JSpinner,
 * JTextArea, JProgressBar, JTabbedPane және Submit батырмасы.
 * Кітапхана тақырыбына сай «Кітапқа өтінім» формасы ретінде жасалған.
 * Дизайн толығымен AppStyle әдістері арқылы беріледі.
 */
public class ComponentsPanel extends JPanel {

    private final JComboBox<String> genreBox =
            new JComboBox<>(new String[]{"Таңдаңыз", "Роман", "Ғылыми", "Тарих", "Поэзия"});
    private final JCheckBox kazakhCheck = new JCheckBox("Қазақ тілінде");
    private final JCheckBox newCheck = new JCheckBox("Жаңа шығарылым");
    private final JCheckBox illustratedCheck = new JCheckBox("Суретті");
    private final JRadioButton paperRadio = new JRadioButton("Қағаз");
    private final JRadioButton ebookRadio = new JRadioButton("Электронды");
    private final JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextArea commentArea = new JTextArea(5, 30);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTabbedPane tabs = new JTabbedPane();
    private final JButton submitButton = new JButton("Submit");

    public ComponentsPanel() {
        setLayout(new BorderLayout(0, 16));
        AppStyle.stylePage(this);

        JLabel title = new JLabel("Кітапқа өтінім (компоненттер)");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        buildTabs();
        add(tabs, BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        applyStyles();
        attachProgressListeners();
        updateProgress();
    }

    private void buildTabs() {
        ButtonGroup group = new ButtonGroup();
        group.add(paperRadio);
        group.add(ebookRadio);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(AppStyle.CARD);
        main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        addRow(main, 0, "Жанр:", genreBox);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        radios.setBackground(AppStyle.CARD);
        radios.add(paperRadio);
        radios.add(ebookRadio);
        addRow(main, 1, "Формат:", radios);
        addRow(main, 2, "Дана саны:", copiesSpinner);

        JPanel extra = new JPanel(new GridBagLayout());
        extra.setBackground(AppStyle.CARD);
        extra.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        checks.setBackground(AppStyle.CARD);
        checks.add(kazakhCheck);
        checks.add(newCheck);
        checks.add(illustratedCheck);
        addRow(extra, 0, "Талаптар:", checks);
        JScrollPane scroll = new JScrollPane(commentArea);
        AppStyle.styleScrollPane(scroll);
        addRow(extra, 1, "Пікір:", scroll);

        tabs.addTab("Негізгі", main);
        tabs.addTab("Қосымша", extra);
    }

    private JPanel buildBottom() {
        JPanel card = new JPanel(new BorderLayout(16, 0));
        AppStyle.styleCard(card);
        JLabel label = new JLabel("Толтырылу:");
        AppStyle.styleLabel(label);
        card.add(label, BorderLayout.WEST);
        card.add(progressBar, BorderLayout.CENTER);
        card.add(submitButton, BorderLayout.EAST);
        submitButton.addActionListener(e -> submit());
        return card;
    }

    private void addRow(JPanel p, int row, String text, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.NORTHWEST;

        JLabel l = new JLabel(text);
        AppStyle.styleLabel(l);
        c.gridx = 0;
        p.add(l, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(comp, c);
    }

    private void applyStyles() {
        AppStyle.styleComboBox(genreBox);
        AppStyle.styleCheckBox(kazakhCheck);
        AppStyle.styleCheckBox(newCheck);
        AppStyle.styleCheckBox(illustratedCheck);
        AppStyle.styleRadioButton(paperRadio);
        AppStyle.styleRadioButton(ebookRadio);
        AppStyle.styleSpinner(copiesSpinner);
        AppStyle.styleTextArea(commentArea);
        AppStyle.styleProgressBar(progressBar);
        AppStyle.styleTabbedPane(tabs);
        AppStyle.styleButton(submitButton);
    }

    private void attachProgressListeners() {
        genreBox.addActionListener(e -> updateProgress());
        paperRadio.addActionListener(e -> updateProgress());
        ebookRadio.addActionListener(e -> updateProgress());
        kazakhCheck.addActionListener(e -> updateProgress());
        newCheck.addActionListener(e -> updateProgress());
        illustratedCheck.addActionListener(e -> updateProgress());
        commentArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateProgress(); }
            public void removeUpdate(DocumentEvent e) { updateProgress(); }
            public void changedUpdate(DocumentEvent e) { updateProgress(); }
        });
    }

    /** Өрістер толтырылған сайын ProgressBar жаңарады (4 қадам × 25%). */
    private void updateProgress() {
        int done = 0;
        if (genreBox.getSelectedIndex() > 0) done++;
        if (paperRadio.isSelected() || ebookRadio.isSelected()) done++;
        if (kazakhCheck.isSelected() || newCheck.isSelected() || illustratedCheck.isSelected()) done++;
        if (!commentArea.getText().isBlank()) done++;
        progressBar.setValue(done * 25);
    }

    /** Таңдалған және енгізілген деректерді жинап, JOptionPane-де көрсетеді. */
    private void submit() {
        List<String> wishes = new ArrayList<>();
        if (kazakhCheck.isSelected()) wishes.add("Қазақ тілінде");
        if (newCheck.isSelected()) wishes.add("Жаңа шығарылым");
        if (illustratedCheck.isSelected()) wishes.add("Суретті");

        String format = paperRadio.isSelected() ? "Қағаз"
                : ebookRadio.isSelected() ? "Электронды" : "таңдалмаған";

        String message = "Жанр: " + genreBox.getSelectedItem()
                + "\nФормат: " + format
                + "\nДана саны: " + copiesSpinner.getValue()
                + "\nТалаптар: " + (wishes.isEmpty() ? "таңдалмаған" : String.join(", ", wishes))
                + "\nПікір: " + (commentArea.getText().isBlank() ? "-" : commentArea.getText().trim())
                + "\nТолтырылу: " + progressBar.getValue() + "%";

        JOptionPane.showMessageDialog(this, message, "Енгізілген деректер", JOptionPane.INFORMATION_MESSAGE);
    }
}