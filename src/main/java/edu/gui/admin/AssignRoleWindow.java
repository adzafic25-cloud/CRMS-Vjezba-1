package edu.gui.admin;

import edu.model.User;
import edu.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class AssignRoleWindow extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(AssignRoleWindow.class.getName());
    private final UserService userService;

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField usernameField;
    private JComboBox<String> roleComboBox;
    private JCheckBox activeCheckBox;

    public AssignRoleWindow() {
        userService = new UserService();

        setTitle("Assign Roles & Activate Users");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadUsers();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Forma gore
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("User Role & Status"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        inputPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        usernameField.setEditable(false); // samo za prikaz
        inputPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        roleComboBox = new JComboBox<>(new String[]{"Admin", "Detective", "Policeman", "Public"});
        inputPanel.add(roleComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Active:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        activeCheckBox = new JCheckBox();
        inputPanel.add(activeCheckBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton updateButton = new JButton("Update User Status/Role");
        inputPanel.add(updateButton, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Tabela dolje
        tableModel = new DefaultTableModel(
                new String[]{"Username", "Role", "Active Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        updateButton.addActionListener(e -> updateUser());

        // Odabir reda puni formu
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() != -1) {
                displaySelectedUser();
            }
        });
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = userService.getAllUsers();
        for (User user : users) {
            tableModel.addRow(new Object[]{user.getUsername(), user.getRole(), user.isActive()});
        }
        LOGGER.info("Users loaded into table.");
    }

    private void displaySelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) return;

        usernameField.setText((String) tableModel.getValueAt(selectedRow, 0));
        roleComboBox.setSelectedItem(tableModel.getValueAt(selectedRow, 1));
        activeCheckBox.setSelected((Boolean) tableModel.getValueAt(selectedRow, 2));
    }

    private void updateUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = (String) tableModel.getValueAt(selectedRow, 0);
        String newRole = roleComboBox.getSelectedItem().toString();
        boolean newActiveStatus = activeCheckBox.isSelected();

        if (userService.updateUserRoleAndStatus(username, newRole, newActiveStatus)) {
            JOptionPane.showMessageDialog(this, "User updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        usernameField.setText("");
        roleComboBox.setSelectedIndex(0);
        activeCheckBox.setSelected(false);
        userTable.clearSelection();
    }
}
