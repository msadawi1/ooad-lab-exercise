package ui;

import java.awt.*;
import javax.swing.*;
import model.User;
import service.UserService;

public class LoginPanel extends JPanel {
    private MainFrame mainFrame;
    private UserService userService;

    private JTextField nameField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;
    private JButton loginButton;

    // Font constants
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.userService = new UserService();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel("FCI Seminar Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(25, 25, 112));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Postgraduate Academic Research Seminar");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        subtitleLabel.setForeground(new Color(70, 70, 70));
        gbc.gridy = 1;
        add(subtitleLabel, gbc);

        // Login Panel
        JPanel loginFormPanel = new JPanel(new GridBagLayout());
        loginFormPanel.setBackground(Color.WHITE);
        loginFormPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        formGbc.fill = GridBagConstraints.HORIZONTAL;

        // Login title
        JLabel loginTitle = new JLabel("Login");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 24));
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        loginFormPanel.add(loginTitle, formGbc);

        // Name
        formGbc.gridwidth = 1;
        formGbc.gridy = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(LABEL_FONT);
        loginFormPanel.add(nameLabel, formGbc);

        nameField = new JTextField(20);
        nameField.setFont(FIELD_FONT);
        formGbc.gridx = 1;
        loginFormPanel.add(nameField, formGbc);

        // Email
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(LABEL_FONT);
        loginFormPanel.add(emailLabel, formGbc);

        emailField = new JTextField(20);
        emailField.setFont(FIELD_FONT);
        formGbc.gridx = 1;
        loginFormPanel.add(emailField, formGbc);

        // Role
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(LABEL_FONT);
        loginFormPanel.add(roleLabel, formGbc);

        String[] roles = {"Student", "Evaluator", "Coordinator"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(FIELD_FONT);
        formGbc.gridx = 1;
        loginFormPanel.add(roleComboBox, formGbc);

        // Login Button
        loginButton = new JButton("Login");
        loginButton.setFont(BUTTON_FONT);
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(120, 40));
        formGbc.gridx = 0;
        formGbc.gridy = 4;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.fill = GridBagConstraints.NONE;
        formGbc.insets = new Insets(25, 10, 10, 10);
        loginFormPanel.add(loginButton, formGbc);

        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        add(loginFormPanel, gbc);

        // Action Listener
        loginButton.addActionListener(e -> performLogin());

        // Enter key to login
        emailField.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both name and email.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userService.createAndLogin(name, email, role);
        if (user != null) {
            clearFields();
            mainFrame.login(user);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Login failed. Email may already be registered with a different role.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        roleComboBox.setSelectedIndex(0);
    }
}
