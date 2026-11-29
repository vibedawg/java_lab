package org.example;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Қосымшаның бірыңғай дизайны. Барлық компоненттердің безендірілуі
 * осы класстың әдістері арқылы орындалады.
 */
public final class AppStyle {

    // ---- Негізгі түстер ----
    public static final Color BACKGROUND = new Color(0xF4F6FA);
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_DARK = new Color(0x3730A3);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color TEXT_LIGHT = new Color(0x6B7280);
    public static final Color SIDEBAR = new Color(0x1E1B4B);
    public static final Color SIDEBAR_TEXT = new Color(0xE0E7FF);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD1D5DB);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color SELECTION = new Color(0xE0E7FF);

    // ---- Қаріптер ----
    public static final Font FONT_BASE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_MENU = new Font("Segoe UI", Font.BOLD, 15);

    private AppStyle() {
    }

    /** JOptionPane сияқты стандартты терезелерге ортақ стиль. */
    public static void installGlobal() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageFont", FONT_BASE);
        UIManager.put("OptionPane.buttonFont", FONT_BOLD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("Label.font", FONT_BASE);
    }

    // ---- Беттер мен карточкалар ----
    public static void stylePage(JComponent c) {
        c.setBackground(BACKGROUND);
        c.setBorder(new EmptyBorder(20, 24, 20, 24));
    }

    public static void styleCard(JPanel p) {
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)));
    }

    public static void styleTitle(JLabel l) {
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT);
    }

    public static void styleLabel(JLabel l) {
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT);
    }

    // ---- Батырмалар ----
    public static void styleButton(JButton b) {
        styleButton(b, PRIMARY);
    }

    public static void styleButton(JButton b, Color bg) {
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleSidebarButton(JButton b, boolean active) {
        b.setFont(FONT_MENU);
        b.setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
        b.setBackground(active ? PRIMARY : SIDEBAR);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(12, 20, 12, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleSidebar(JPanel p) {
        p.setBackground(SIDEBAR);
    }

    // ---- Кестелер ----
    public static void styleTable(JTable t) {
        t.setFont(FONT_BASE);
        t.setForeground(TEXT);
        t.setBackground(CARD);
        t.setRowHeight(30);
        t.setGridColor(new Color(0xE5E7EB));
        t.setSelectionBackground(SELECTION);
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, sel, focus, row, col);
                l.setBackground(PRIMARY);
                l.setForeground(Color.WHITE);
                l.setFont(FONT_BOLD);
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                return l;
            }
        });
    }

    // ---- Мәтін өрістері ----
    public static void styleTextField(JTextField f) {
        f.setFont(FONT_BASE);
        f.setForeground(TEXT);
        f.setBackground(CARD);
        f.setBorder(fieldBorder());
    }

    public static void styleComboBox(JComboBox<?> c) {
        c.setFont(FONT_BASE);
        c.setForeground(TEXT);
        c.setBackground(CARD);
        c.setBorder(new LineBorder(BORDER, 1, true));
    }

    public static void styleCheckBox(JCheckBox c) {
        c.setFont(FONT_BASE);
        c.setForeground(TEXT);
        c.setBackground(CARD);
        c.setFocusPainted(false);
    }

    public static void styleRadioButton(JRadioButton r) {
        r.setFont(FONT_BASE);
        r.setForeground(TEXT);
        r.setBackground(CARD);
        r.setFocusPainted(false);
    }

    public static void styleSpinner(JSpinner s) {
        s.setFont(FONT_BASE);
        s.setBorder(new LineBorder(BORDER, 1, true));
        JComponent editor = s.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(FONT_BASE);
            tf.setForeground(TEXT);
            tf.setBackground(CARD);
        }
    }

    public static void styleTextArea(JTextArea a) {
        a.setFont(FONT_BASE);
        a.setForeground(TEXT);
        a.setBackground(CARD);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    public static void styleProgressBar(JProgressBar p) {
        p.setFont(FONT_BOLD);
        p.setForeground(PRIMARY);
        p.setBackground(new Color(0xE5E7EB));
        p.setBorder(new LineBorder(BORDER, 1, true));
        p.setStringPainted(true);
        p.setPreferredSize(new Dimension(p.getPreferredSize().width, 24));
    }

    // ---- Қойындылар мен айналдыру аймақтары ----
    public static void styleTabbedPane(JTabbedPane t) {
        t.setFont(FONT_BOLD);
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setBorder(new LineBorder(BORDER, 1, true));
    }

    public static void styleScrollPane(JScrollPane s) {
        s.setBorder(new LineBorder(BORDER, 1, true));
        s.getViewport().setBackground(CARD);
        s.setBackground(CARD);
    }

    private static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8));
    }
}