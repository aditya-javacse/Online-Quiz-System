package view;

import com.formdev.flatlaf.FlatLightLaf;
import controller.MainController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import service.AuthService;

public class LoginFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    // Login Form Components
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JComboBox<String> roleCombo;

    // Register Form Components
    private JTextField regNameField;
    private JTextField regEmailField;
    private JPasswordField regPasswordField;
    private JComboBox<String> regRoleCombo;

    // MFA / OTP Components
    private JTextField mfaField;
    private String mfaEmailContext = "";

    public LoginFrame() {
        setTitle("Online Quiz System - Authentication Console");
        setSize(480, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Apply FlatLaf Light Look and Feel
        FlatLightLaf.setup();

        setupLoginPanel();
        setupRegisterPanel();
        setupMFAPanel();

        add(container);
        cardLayout.show(container, "LOGIN");
    }

    private void setupLoginPanel() {
        JPanel loginPanel = new JPanel(new BorderLayout());
        loginPanel.setBackground(Color.WHITE);

        // Title Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(79, 70, 229)); // Slate Indigo
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));

        JLabel title = new JLabel("ONLINE QUIZ PORTAL", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Enterprise Assessment System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(224, 231, 255));
        header.add(subtitle, BorderLayout.SOUTH);

        loginPanel.add(header, BorderLayout.NORTH);

        // Fields Panel
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JLabel lblEmail = new JLabel("Email Address");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginEmailField = new JTextField();
        loginEmailField.putClientProperty("JTextField.placeholderText", "Enter email address...");

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginPasswordField = new JPasswordField();
        loginPasswordField.putClientProperty("JTextField.placeholderText", "Enter password...");

        JLabel lblRole = new JLabel("Account Role");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});

        fields.add(lblEmail, gbc);
        fields.add(loginEmailField, gbc);
        fields.add(lblPass, gbc);
        fields.add(loginPasswordField, gbc);
        fields.add(lblRole, gbc);
        fields.add(roleCombo, gbc);

        // Buttons Panel
        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setBackground(Color.WHITE);
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.fill = GridBagConstraints.HORIZONTAL;
        gbcBtn.insets = new Insets(6, 0, 6, 0);
        gbcBtn.gridwidth = GridBagConstraints.REMAINDER;

        JButton btnLogin = new JButton("SIGN IN");
        btnLogin.setBackground(new Color(79, 70, 229));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.addActionListener(e -> handleLogin());

        JButton btnGoRegister = new JButton("Create an Account");
        btnGoRegister.setBorderPainted(false);
        btnGoRegister.setContentAreaFilled(false);
        btnGoRegister.setForeground(new Color(79, 70, 229));
        btnGoRegister.addActionListener(e -> cardLayout.show(container, "REGISTER"));

        JButton btnForgot = new JButton("Forgot Password? Reset via OTP");
        btnForgot.setBorderPainted(false);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setForeground(Color.GRAY);
        btnForgot.addActionListener(e -> handleForgotPassword());

        buttons.add(btnLogin, gbcBtn);
        buttons.add(btnGoRegister, gbcBtn);
        buttons.add(btnForgot, gbcBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(fields, BorderLayout.CENTER);
        centerPanel.add(buttons, BorderLayout.SOUTH);

        loginPanel.add(centerPanel, BorderLayout.CENTER);
        container.add(loginPanel, "LOGIN");
    }

    private void setupRegisterPanel() {
        JPanel regPanel = new JPanel(new BorderLayout());
        regPanel.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(16, 185, 129)); // Soft Emerald
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));

        JLabel title = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        regPanel.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JLabel lblName = new JLabel("Full Name");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        regNameField = new JTextField();

        JLabel lblEmail = new JLabel("Email Address");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        regEmailField = new JTextField();

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        regPasswordField = new JPasswordField();

        JLabel lblRole = new JLabel("Account Role");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        regRoleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR"});

        fields.add(lblName, gbc);
        fields.add(regNameField, gbc);
        fields.add(lblEmail, gbc);
        fields.add(regEmailField, gbc);
        fields.add(lblPass, gbc);
        fields.add(regPasswordField, gbc);
        fields.add(lblRole, gbc);
        fields.add(regRoleCombo, gbc);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setBackground(Color.WHITE);
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.fill = GridBagConstraints.HORIZONTAL;
        gbcBtn.insets = new Insets(6, 0, 6, 0);
        gbcBtn.gridwidth = GridBagConstraints.REMAINDER;

        JButton btnRegister = new JButton("SIGN UP");
        btnRegister.setBackground(new Color(16, 185, 129));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegister.addActionListener(e -> handleRegister());

        JButton btnGoLogin = new JButton("Already have an account? Sign In");
        btnGoLogin.setBorderPainted(false);
        btnGoLogin.setContentAreaFilled(false);
        btnGoLogin.setForeground(new Color(16, 185, 129));
        btnGoLogin.addActionListener(e -> cardLayout.show(container, "LOGIN"));

        buttons.add(btnRegister, gbcBtn);
        buttons.add(btnGoLogin, gbcBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(fields, BorderLayout.CENTER);
        centerPanel.add(buttons, BorderLayout.SOUTH);

        regPanel.add(centerPanel, BorderLayout.CENTER);
        container.add(regPanel, "REGISTER");
    }

    private void setupMFAPanel() {
        JPanel mfaPanel = new JPanel(new BorderLayout());
        mfaPanel.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(245, 158, 11)); // Amber Warning
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));

        JLabel title = new JLabel("SECURITY VERIFICATION", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        mfaPanel.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JLabel lblMfa = new JLabel("Enter 6-Digit MFA Verification Code", SwingConstants.CENTER);
        lblMfa.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mfaField = new JTextField();
        mfaField.setHorizontalAlignment(SwingConstants.CENTER);
        mfaField.setFont(new Font("Segoe UI", Font.BOLD, 20));

        fields.add(lblMfa, gbc);
        fields.add(mfaField, gbc);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setBackground(Color.WHITE);
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.fill = GridBagConstraints.HORIZONTAL;
        gbcBtn.insets = new Insets(6, 0, 6, 0);
        gbcBtn.gridwidth = GridBagConstraints.REMAINDER;

        JButton btnVerify = new JButton("VERIFY CODE");
        btnVerify.setBackground(new Color(245, 158, 11));
        btnVerify.setForeground(Color.WHITE);
        btnVerify.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVerify.addActionListener(e -> handleMfaVerification());

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBorderPainted(false);
        btnCancel.setContentAreaFilled(false);
        btnCancel.setForeground(Color.GRAY);
        btnCancel.addActionListener(e -> cardLayout.show(container, "LOGIN"));

        buttons.add(btnVerify, gbcBtn);
        buttons.add(btnCancel, gbcBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(fields, BorderLayout.CENTER);
        centerPanel.add(buttons, BorderLayout.SOUTH);

        mfaPanel.add(centerPanel, BorderLayout.CENTER);
        container.add(mfaPanel, "MFA");
    }

    private void handleLogin() {
        String email = loginEmailField.getText().trim();
        String pass = new String(loginPasswordField.getPassword());
        String expectedRole = (String) roleCombo.getSelectedItem();

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password.", "Form Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AuthService.LoginResult res = AuthService.getInstance().login(email, pass);
        if (res.success) {
            if (!res.user.getRole().equalsIgnoreCase(expectedRole)) {
                JOptionPane.showMessageDialog(this, "Access Denied: Role mismatch.", "Authentication Error", JOptionPane.ERROR_MESSAGE);
                AuthService.getInstance().logout();
                return;
            }

            if ("MFA_REQUIRED".equals(res.status)) {
                mfaEmailContext = email;
                mfaField.setText("");
                cardLayout.show(container, "MFA");
            } else {
                dispose();
                MainController.showDashboard(res.user);
            }
        } else {
            JOptionPane.showMessageDialog(this, res.status, "Login Failure", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String pass = new String(regPasswordField.getPassword());
        String role = (String) regRoleCombo.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Form Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = AuthService.getInstance().register(name, email, pass, role);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Registration Successful! Please sign in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            cardLayout.show(container, "LOGIN");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleMfaVerification() {
        String code = mfaField.getText().trim();
        if (code.equals("123456")) { // Simple static demo MFA code
            dispose();
            MainController.showDashboard(AuthService.getInstance().getCurrentUser());
        } else {
            JOptionPane.showMessageDialog(this, "Invalid verification code. Please try again.", "MFA Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleForgotPassword() {
        String email = JOptionPane.showInputDialog(this, "Enter your registered email address:");
        if (email == null || email.trim().isEmpty()) return;

        boolean sent = AuthService.getInstance().sendPasswordResetOTP(email.trim());
        if (!sent) {
            JOptionPane.showMessageDialog(this, "Email address not found.", "Reset Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String otp = JOptionPane.showInputDialog(this, "Check your email logs and enter the 6-digit OTP code:");
        if (otp == null || otp.trim().isEmpty()) return;

        String newPass = JOptionPane.showInputDialog(this, "Enter your new secure password:");
        if (newPass == null || newPass.trim().isEmpty()) return;

        boolean ok = AuthService.getInstance().resetPasswordWithOTP(email.trim(), otp.trim(), newPass.trim());
        if (ok) {
            JOptionPane.showMessageDialog(this, "Password successfully updated! You can now log in.", "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to reset password. OTP code might be incorrect or expired.", "Reset Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
