package edu.gui.crimes;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.service.CrimeService;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class CrimeWindow extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(CrimeWindow.class.getName());
    private final CrimeService service;
    private final String userRole;

    // Isti redoslijed kao redovi u tabeli - odatle uzimamo ObjectId odabranog djela
    private List<Crime> crimes;

    private JTable crimeTable;
    private DefaultTableModel tableModel;
    private JTextField crimeIdField;
    private JTextField titleField;
    private JComboBox<CrimeType> typeComboBox;
    private JTextField locationField;
    private JTextField dateField;
    private JComboBox<String> statusComboBox;
    private JTextField xCoordField;
    private JTextField yCoordField;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    public CrimeWindow(String userRole) {
        this.userRole = userRole;
        this.service = new CrimeService();

        setTitle("Crime Records");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        applyRolePermissions();
        loadCrimes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Forma gore
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Crime Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        crimeIdField = new JTextField(20);
        titleField = new JTextField(20);
        typeComboBox = new JComboBox<>(CrimeType.values());
        locationField = new JTextField(20);
        dateField = new JTextField(20);
        statusComboBox = new JComboBox<>(new String[]{
                "Reported", "Under Investigation", "Solved", "Unsolved", "Closed"});
        xCoordField = new JTextField(20);
        yCoordField = new JTextField(20);

        addRow(inputPanel, gbc, 0, "Crime ID:", crimeIdField);
        addRow(inputPanel, gbc, 1, "Title:", titleField);
        addRow(inputPanel, gbc, 2, "Type:", typeComboBox);
        addRow(inputPanel, gbc, 3, "Location:", locationField);
        addRow(inputPanel, gbc, 4, "Date:", dateField);
        addRow(inputPanel, gbc, 5, "Status:", statusComboBox);
        addRow(inputPanel, gbc, 6, "X-Coord:", xCoordField);
        addRow(inputPanel, gbc, 7, "Y-Coord:", yCoordField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton = new JButton("Add Crime");
        updateButton = new JButton("Update Selected Crime");
        deleteButton = new JButton("Delete Selected Crime");
        JButton clearButton = new JButton("Clear Fields");
        JButton exitButton = new JButton("Exit");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        inputPanel.add(buttonPanel, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Tabela dolje
        tableModel = new DefaultTableModel(
                new String[]{"Crime ID", "Title", "Type", "Location",
                        "Date", "Status", "X-Coord", "Y-Coord"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        crimeTable = new JTable(tableModel);
        crimeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(crimeTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCrime());
        updateButton.addActionListener(e -> updateCrime());
        deleteButton.addActionListener(e -> deleteCrime());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());

        // Odabir reda puni formu
        crimeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && crimeTable.getSelectedRow() != -1) {
                displaySelectedCrime();
            }
        });
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(component, gbc);
    }

    private void applyRolePermissions() {
        boolean mozeMijenjati = userRole.equalsIgnoreCase("Admin")
                || userRole.equalsIgnoreCase("Detective")
                || userRole.equalsIgnoreCase("Policeman");
        addButton.setEnabled(mozeMijenjati);
        updateButton.setEnabled(mozeMijenjati);
        deleteButton.setEnabled(mozeMijenjati);
    }

    private void loadCrimes() {
        tableModel.setRowCount(0);
        crimes = service.getAllCrimes();
        for (Crime c : crimes) {
            tableModel.addRow(new Object[]{
                    c.getCrimeId(),
                    c.getTitle(),
                    c.getType(),
                    c.getLocation(),
                    c.getDate(),
                    c.getStatus(),
                    c.getXCoordinate(),
                    c.getYCoordinate()
            });
        }
        LOGGER.info(crimes.size() + " crimes loaded into table.");
    }

    private void displaySelectedCrime() {
        Crime c = crimes.get(crimeTable.getSelectedRow());

        crimeIdField.setText(c.getCrimeId());
        titleField.setText(c.getTitle());
        typeComboBox.setSelectedItem(c.getType());
        locationField.setText(c.getLocation());
        dateField.setText(c.getDate());
        statusComboBox.setSelectedItem(c.getStatus());
        // null znaci "ne znamo gdje", pa polje ostaje prazno
        xCoordField.setText(c.getXCoordinate() == null ? "" : c.getXCoordinate().toString());
        yCoordField.setText(c.getYCoordinate() == null ? "" : c.getYCoordinate().toString());
    }

    // Cita formu i provjerava unos. Vraca null ako nesto nije u redu.
    private Crime readForm() {
        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();

        if (crimeId.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Crime ID and Title cannot be empty.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        Integer x;
        Integer y;
        try {
            x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.valueOf(xCoordField.getText().trim());
            y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.valueOf(yCoordField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Coordinates must be whole numbers or empty.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        return new Crime(
                crimeId,
                title,
                (CrimeType) typeComboBox.getSelectedItem(),
                locationField.getText().trim(),
                dateField.getText().trim(),
                statusComboBox.getSelectedItem().toString(),
                x,
                y
        );
    }

    private void addCrime() {
        Crime crime = readForm();
        if (crime == null) return;

        if (service.getCrimeByAppId(crime.getCrimeId()).isPresent()) {
            JOptionPane.showMessageDialog(this, "Crime ID already exists.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        service.addCrime(crime);
        JOptionPane.showMessageDialog(this, "Crime added successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
        loadCrimes();
    }

    private void updateCrime() {
        int selectedRow = crimeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a crime to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Crime selected = crimes.get(selectedRow);
        Crime changed = readForm();
        if (changed == null) return;

        // Novi Crime ID ne smije vec pripadati nekom drugom djelu
        Optional<Crime> existing = service.getCrimeByAppId(changed.getCrimeId());
        if (existing.isPresent() && !existing.get().getId().equals(selected.getId())) {
            JOptionPane.showMessageDialog(this, "Crime ID already exists.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Document updates = new Document()
                .append("crimeId", changed.getCrimeId())
                .append("title", changed.getTitle())
                .append("type", changed.getType().name())
                .append("location", changed.getLocation())
                .append("date", changed.getDate())
                .append("status", changed.getStatus())
                .append("xCoordinate", changed.getXCoordinate())
                .append("yCoordinate", changed.getYCoordinate());

        service.updateCrime(selected.getId(), updates);
        JOptionPane.showMessageDialog(this, "Crime updated successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
        loadCrimes();
    }

    private void deleteCrime() {
        int selectedRow = crimeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a crime to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Crime selected = crimes.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete crime: " + selected.getCrimeId() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteCrime(selected.getId());
            JOptionPane.showMessageDialog(this, "Crime deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCrimes();
        }
    }

    private void clearFields() {
        crimeIdField.setText("");
        titleField.setText("");
        typeComboBox.setSelectedIndex(0);
        locationField.setText("");
        dateField.setText("");
        statusComboBox.setSelectedIndex(0);
        xCoordField.setText("");
        yCoordField.setText("");
        crimeTable.clearSelection();
    }
}
