package mms;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class MainFrame extends JFrame {
    private static final String[] LABELS =
            {"Register No", "Name", "Mentor", "Marks (0-100)", "Classes Attended", "Total Classes"};

    private final MenteeStore store;
    private final JTextField[] fields = new JTextField[LABELS.length];
    private final JTextField search = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]
            {"Register No", "Name", "Mentor", "Marks", "Attended", "Total", "Attendance %"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int c) {
            return c == 3 ? Double.class : c == 4 || c == 5 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public MainFrame(MenteeStore store) {
        super("Mentor-Mentee Management System");
        this.store = store;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Mentee Details"));
        for (int i = 0; i < LABELS.length; i++) {
            form.add(new JLabel(LABELS[i]));
            form.add(fields[i] = new JTextField(14));
        }
        JPanel buttons = new JPanel();
        button(buttons, "Add", this::addMentee);
        button(buttons, "Update", this::updateMentee);
        button(buttons, "Delete", this::deleteMentee);
        button(buttons, "Clear", this::clearForm);
        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);
        left.add(buttons, BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(search);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());
        JPanel right = new JPanel(new BorderLayout());
        right.add(top, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        refresh();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 480);
        setLocationRelativeTo(null);
    }

    private interface Action { void run() throws IOException; }

    private void button(JPanel panel, String text, Action action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                error("Marks and class counts must be numbers.");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            } catch (IOException ex) {
                error("Could not save: " + ex.getMessage());
            }
        });
        panel.add(b);
    }

    private Mentee readForm() {
        return new Mentee(text(0), text(1), text(2), Double.parseDouble(text(3)),
                Integer.parseInt(text(4)), Integer.parseInt(text(5)));
    }

    private String text(int i) { return fields[i].getText().strip(); }

    private void addMentee() throws IOException {
        store.add(readForm());
        refresh();
        clearForm();
    }

    private void updateMentee() throws IOException {
        String regNo = selectedRegNo();
        store.update(regNo, readForm());
        refresh();
        clearForm();
    }

    private void deleteMentee() throws IOException {
        String regNo = selectedRegNo();
        if (JOptionPane.showConfirmDialog(this, "Delete " + regNo + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        store.delete(regNo);
        refresh();
        clearForm();
    }

    private String selectedRegNo() {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a mentee first.");
        return (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int m = table.convertRowIndexToModel(row);
        for (int i = 0; i < fields.length; i++)
            fields[i].setText(String.valueOf(model.getValueAt(m, i)));
    }

    private void clearForm() {
        table.clearSelection();
        for (JTextField f : fields) f.setText("");
    }

    private void refresh() {
        model.setRowCount(0);
        for (Mentee m : store.all())
            model.addRow(new Object[]{m.regNo(), m.name(), m.mentor(), m.marks(),
                    m.attended(), m.totalClasses(), String.format("%6.1f", m.attendancePercent())});
    }

    private void filter() {
        String q = search.getText().strip();
        sorter.setRowFilter(q.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), 0, 1, 2));
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
