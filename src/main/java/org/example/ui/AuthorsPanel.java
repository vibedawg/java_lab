package org.example.ui;

import org.example.model.Author;
import org.example.service.AuthorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AuthorsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Аты-жөні"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final AuthorController controller;

    public AuthorsPanel(AuthorService service) {
        super(new BorderLayout(0, 16));
        AppStyle.stylePage(this);
        controller = new AuthorController(service, model, this);

        JLabel title = new JLabel("Авторлар тізімі");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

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
        add(buttons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> controller.delete(table.getSelectedRow()));
        refreshBtn.addActionListener(e -> controller.load());
    }

    /** Бетке өткенде тізімді жаңарту үшін. */
    public void reload() {
        controller.load();
    }

    private void onAdd() {
        String initial = "";
        while (true) {
            String name = askName(initial, "Жаңа автор");
            if (name == null) return;
            if (controller.validateName(name, 0)) {
                controller.add(name);
                return;
            }
            initial = name;
        }
    }

    private void onEdit() {
        Author existing = controller.getAuthorAt(table.getSelectedRow());
        if (existing == null) {
            controller.showSelectError();
            return;
        }
        String initial = existing.getFullName();
        while (true) {
            String name = askName(initial, "Авторды өзгерту");
            if (name == null) return;
            if (controller.validateName(name, existing.getId())) {
                controller.edit(existing.getId(), name);
                return;
            }
            initial = name;
        }
    }

    /** Атын енгізу диалогы. Болдырмаса, null қайтарады. */
    private String askName(String initial, String dialogTitle) {
        JTextField field = new JTextField(initial, 20);
        AppStyle.styleTextField(field);
        JLabel label = new JLabel("Аты-жөні:");
        AppStyle.styleLabel(label);

        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.setBackground(AppStyle.CARD);
        form.add(label);
        form.add(field);

        int res = JOptionPane.showConfirmDialog(this, form, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return res == JOptionPane.OK_OPTION ? field.getText() : null;
    }
}
