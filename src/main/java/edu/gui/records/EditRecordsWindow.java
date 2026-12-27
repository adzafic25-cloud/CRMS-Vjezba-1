package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class EditRecordsWindow extends JFrame {

    private final CriminalRecordService service;
    private CriminalRecord loadedRecord;

    private JTextField searchRecordIdField;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    public EditRecordsWindow() {
        this.service = new CriminalRecordService();
        setTitle("Edit / Delete Criminal Records");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRecordIdField = new JTextField(18);
        JButton searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Record ID:"));
        searchPanel.add(searchRecordIdField);
        searchPanel.add(searchButton);
        mainPanel.add(searchPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        crimeField = new JTextField(20);
        sentenceField = new JTextField(20);
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other", "Unknown"});
        nationalityField = new JTextField(20);
        bailStatusField = new JTextField(20);
        jailTermField = new JTextField(20);

        addRow(formPanel, gbc, 0, "Name:", nameField);
        addRow(formPanel, gbc, 1, "Crime:", crimeField);
        addRow(formPanel, gbc, 2, "Sentence (Years):", sentenceField);
        addRow(formPanel, gbc, 3, "Gender:", genderComboBox);
        addRow(formPanel, gbc, 4, "Nationality:", nationalityField);
        addRow(formPanel, gbc, 5, "Bail Status:", bailStatusField);
        addRow(formPanel, gbc, 6, "Jail Term:", jailTermField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton updateButton = new JButton("Update Record");
        JButton deleteButton = new JButton("Delete Record");
        JButton clearButton = new JButton("Clear Form");
        JButton exitButton = new JButton("Exit");

        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        searchButton.addActionListener(e -> searchRecord());
        updateButton.addActionListener(e -> updateRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(component, gbc);
    }

    private void searchRecord() {
        String recordId = searchRecordIdField.getText().trim();
        if (recordId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Record ID to search.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Optional<CriminalRecord> found = service.findRecordByAppId(recordId);
        if (found.isPresent()) {
            loadedRecord = found.get();
            nameField.setText(loadedRecord.getName());
            crimeField.setText(loadedRecord.getCrime());
            sentenceField.setText(String.valueOf(loadedRecord.getSentenceYears()));
            genderComboBox.setSelectedItem(loadedRecord.getGender());
            nationalityField.setText(loadedRecord.getNationality());
            bailStatusField.setText(loadedRecord.getBailStatus());
            jailTermField.setText(loadedRecord.getJailTerm());
        } else {
            loadedRecord = null;
            JOptionPane.showMessageDialog(this, "Record not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateRecord() {
        if (loadedRecord == null || loadedRecord.getId() == null) {
            JOptionPane.showMessageDialog(this, "Search and load a record first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int sentenceYears;
        try {
            sentenceYears = Integer.parseInt(sentenceField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sentence (Years) must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Document updates = new Document()
                .append("name", nameField.getText().trim())
                .append("crime", crimeField.getText().trim())
                .append("sentenceYears", sentenceYears)
                .append("gender", genderComboBox.getSelectedItem().toString())
                .append("nationality", nationalityField.getText().trim())
                .append("bailStatus", bailStatusField.getText().trim())
                .append("jailTerm", jailTermField.getText().trim());

        service.updateRecord(loadedRecord.getId(), updates);
        JOptionPane.showMessageDialog(this, "Record updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteRecord() {
        if (loadedRecord == null || loadedRecord.getId() == null) {
            JOptionPane.showMessageDialog(this, "Search and load a record first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete record " + loadedRecord.getRecordId() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteRecord(loadedRecord.getId());
            JOptionPane.showMessageDialog(this, "Record deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        }
    }

    private void clearForm() {
        loadedRecord = null;
        searchRecordIdField.setText("");
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }
}