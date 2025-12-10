package cs3354.addressbook;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AddressBookFrame extends JFrame {

    private final ContactRepository repository;
    private final List<Contact> contacts = new ArrayList<>();
    private JTable table;
    private ContactTableModel model;
    private int nextId = 1;

    public AddressBookFrame() {
        super("CS3354 Address Book");
        this.repository = new FileContactRepository("contacts.txt");
        loadContacts();
        initComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    private void loadContacts() {
        try {
            contacts.clear();
            contacts.addAll(repository.loadAll());
            for (Contact c : contacts) {
                if (c.getId() >= nextId) nextId = c.getId() + 1;
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load contacts: " + e.getMessage());
        }
    }

    private void initComponents() {
        model = new ContactTableModel(contacts);
        table = new JTable(model);

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
    }

    private void onAdd() {
        String name = JOptionPane.showInputDialog(this, "Name:");
        if (name == null || name.isBlank()) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:");
        String email = JOptionPane.showInputDialog(this, "Email:");

        contacts.add(new Contact(nextId++, name.trim(), phone, email));
        model.fireTableDataChanged();
        saveContacts();
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a contact.");
            return;
        }
        Contact c = contacts.get(row);
        String name = JOptionPane.showInputDialog(this, "Name:", c.getName());
        if (name == null || name.isBlank()) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:", c.getPhone());
        String email = JOptionPane.showInputDialog(this, "Email:", c.getEmail());
        c.setName(name.trim());
        c.setPhone(phone);
        c.setEmail(email);
        model.fireTableDataChanged();
        saveContacts();
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a contact to delete.");
            return;
        }
        contacts.remove(row);
        model.fireTableDataChanged();
        saveContacts();
    }

    private void saveContacts() {
        try {
            repository.saveAll(contacts);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save contacts: " + e.getMessage());
        }
    }

    private static class ContactTableModel extends AbstractTableModel {
        private final List<Contact> contacts;
        private final String[] cols = { "ID", "Name", "Phone", "Email" };

        ContactTableModel(List<Contact> contacts) { this.contacts = contacts; }

        @Override public int getRowCount() { return contacts.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Contact c = contacts.get(rowIndex);
            switch (columnIndex) {
                case 0: return c.getId();
                case 1: return c.getName();
                case 2: return c.getPhone();
                case 3: return c.getEmail();
                default: return null;
            }
        }
    }
}
