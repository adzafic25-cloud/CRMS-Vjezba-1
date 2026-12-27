package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;

public class AddCriminalWindow extends JFrame {

    private final CriminalRecordService service;

    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    public AddCriminalWindow() {
        this.service = new CriminalRecordService();
        setTitle("Add Criminal Record");
        setSize(450, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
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

        addRow(panel, gbc, 0, "Name:", nameField);
        addRow(panel, gbc, 1, "Crime:", crimeField);
        addRow(panel, gbc, 2, "Sentence (Years):", sentenceField);
        addRow(panel, gbc, 3, "Gender:", genderComboBox);
        addRow(panel, gbc, 4, "Nationality:", nationalityField);
        addRow(panel, gbc, 5, "Bail Status:", bailStatusField);
        addRow(panel, gbc, 6, "Jail Term:", jailTermField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton addButton = new JButton("Add Record");
        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(buttonPanel, gbc);

        add(panel, BorderLayout.CENTER);

        addButton.addActionListener(e -> saveRecord());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(component, gbc);
    }

    private void saveRecord() {
        String name = nameField.getText().trim();
        String crime = crimeField.getText().trim();
        String sentenceStr = sentenceField.getText().trim();
        String nationality = nationalityField.getText().trim();

        if (name.isEmpty() || crime.isEmpty() || sentenceStr.isEmpty() || nationality.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields (Name, Crime, Sentence, Nationality).",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int sentenceYears;
        try {
            sentenceYears = Integer.parseInt(sentenceStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sentence (Years) must be a valid number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String recordId = "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        CriminalRecord record = new CriminalRecord(
                recordId,
                name,
                crime,
                sentenceYears,
                genderComboBox.getSelectedItem().toString(),
                nationality,
                bailStatusField.getText().trim(),
                jailTermField.getText().trim()
        );

        CriminalRecord addedRecord = service.addRecord(record);
        JOptionPane.showMessageDialog(
                this,
                "Record added successfully. Record ID: " + addedRecord.getRecordId(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
        clearFields();
    }

    private void clearFields() {
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }
}