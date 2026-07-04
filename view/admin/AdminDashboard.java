package view.admin;

import backup.BackupManager;
import dao.StudentDAO;
import dao.UserDAO;
import dao.QuizDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import view.LoginFrame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.User;
import service.AuthService;
import util.DBConnection;
import util.Logger;

public class AdminDashboard extends JFrame {
    private final User adminUser;
    private final UserDAO userDAO = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final QuizDAO quizDAO = new QuizDAO();

    private JTable logsTable;
    private JLabel totalStudentsLabel;
    private JLabel totalInstructorsLabel;
    private JLabel dbEngineLabel;
    private JLabel logSizeLabel;

    public AdminDashboard(User adminUser) {
        this.adminUser = adminUser;
        setTitle("System Admin Console - " + adminUser.getName());
        setSize(920, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("SYSTEM OVERVIEW", setupOverviewTab());
        tabs.addTab("AUDIT LOGS", setupLogsTab());
        tabs.addTab("BACKUP & DISASTER RECOVERY", setupBackupTab());

        add(tabs);

        refreshData();
    }

    private JPanel setupOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Stats Header
        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(new Color(248, 250, 252));

        JPanel card1 = createStatCard("ENROLLED STUDENTS", "0", new Color(79, 70, 229));
        totalStudentsLabel = (JLabel) card1.getClientProperty("valueLabel");

        JPanel card2 = createStatCard("STAFF INSTRUCTORS", "0", new Color(16, 185, 129));
        totalInstructorsLabel = (JLabel) card2.getClientProperty("valueLabel");

        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setBackground(Color.WHITE);
        logoutPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel welcome = new JLabel("Admin Session: " + adminUser.getName(), SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JButton logoutBtn = new JButton("LOG OUT");
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> handleLogout());
        logoutPanel.add(welcome, BorderLayout.CENTER);
        logoutPanel.add(logoutBtn, BorderLayout.SOUTH);

        stats.add(card1);
        stats.add(card2);
        stats.add(logoutPanel);
        panel.add(stats, BorderLayout.NORTH);

        // System Settings / Status Panel
        JPanel center = new JPanel(new GridLayout(1, 2, 15, 0));
        center.setBackground(new Color(248, 250, 252));

        JPanel statusCard = new JPanel(new GridLayout(4, 1, 10, 10));
        statusCard.setBackground(Color.WHITE);
        statusCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        dbEngineLabel = new JLabel("Database Engine: Checking...");
        dbEngineLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        logSizeLabel = new JLabel("Audit Log Count: Checking...");
        logSizeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel mfaRule = new JLabel("System MFA Policy: Enabled (Mock verification code '123456')");
        mfaRule.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mfaRule.setForeground(Color.GRAY);

        JLabel lockRule = new JLabel("Brute-Force Lockout Policy: Active (3 Failed Sign-ins Lockout)");
        lockRule.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lockRule.setForeground(Color.GRAY);

        statusCard.add(dbEngineLabel);
        statusCard.add(logSizeLabel);
        statusCard.add(mfaRule);
        statusCard.add(lockRule);

        center.add(statusCard);

        // Empty dummy panel to keep clean grid layout aspect ratio
        JPanel panelRight = new JPanel();
        panelRight.setBackground(Color.WHITE);
        panelRight.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        JLabel appTitle = new JLabel("<html><body><h2 style='color:#4f46e5;margin:0;'>Assessment Console</h2><p style='color:#64748b;'>Online Quiz System Admin Platform provides access auditing, database backups, automated replication schedules, and disaster recovery procedures.</p></body></html>");
        appTitle.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelRight.add(appTitle);
        center.add(panelRight);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel setupLogsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("SYSTEM AUDIT TRAIL LOGS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        String[] headers = {"Log ID", "Timestamp", "User Email", "Action Activity", "Log Details"};
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        logsTable = new JTable(model);
        panel.add(new JScrollPane(logsTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btnRefresh = new JButton("REFRESH LOG TABLE");
        btnRefresh.addActionListener(e -> refreshData());
        footer.add(btnRefresh);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel setupBackupTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(248, 250, 252));

        // Backup Card
        JPanel backupCard = new JPanel(new BorderLayout(15, 15));
        backupCard.setBackground(Color.WHITE);
        backupCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel backupTitle = new JLabel("Database Snapshots Backups", SwingConstants.CENTER);
        backupTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        JLabel backupDesc = new JLabel("<html><body style='text-align: center; color: #64748b;'>Export the active H2/MySQL schema and table records to a portable SQL file saved in the local 'backups/' directory.</body></html>", SwingConstants.CENTER);

        JButton btnBackup = new JButton("CREATE SQL DATABASE SNAPSHOT");
        btnBackup.setBackground(new Color(79, 70, 229));
        btnBackup.setForeground(Color.WHITE);
        btnBackup.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBackup.addActionListener(e -> {
            String path = BackupManager.createBackup();
            if (path != null) {
                JOptionPane.showMessageDialog(this, "System snapshot successfully compiled and saved to:\n" + path, "Backup Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to compile SQL snapshot.", "Backup Failure", JOptionPane.ERROR_MESSAGE);
            }
        });

        backupCard.add(backupTitle, BorderLayout.NORTH);
        backupCard.add(backupDesc, BorderLayout.CENTER);
        backupCard.add(btnBackup, BorderLayout.SOUTH);

        // Restore Card
        JPanel restoreCard = new JPanel(new BorderLayout(15, 15));
        restoreCard.setBackground(Color.WHITE);
        restoreCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel restoreTitle = new JLabel("Restore Database States", SwingConstants.CENTER);
        restoreTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel restoreDesc = new JLabel("<html><body style='text-align: center; color: #64748b;'>Restore previous states by running exported SQL files. WARNING: This clears all current records before inserting values!</body></html>", SwingConstants.CENTER);

        JButton btnRestore = new JButton("LOAD & RESTORE BACKUP FILE");
        btnRestore.setBackground(new Color(239, 68, 68));
        btnRestore.setForeground(Color.WHITE);
        btnRestore.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRestore.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(new File("backups"));
            int choice = chooser.showOpenDialog(this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you absolutely sure you want to load " + file.getName() + "? \n" +
                    "This action replaces current data and cannot be undone!", 
                    "Confirm Database Restructure", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean ok = BackupManager.restoreBackup(file.getAbsolutePath());
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Database restoration successful!", "Restore Complete", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this, "Disaster recovery failed during batch insertions.", "Disaster Recovery Fail", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        restoreCard.add(restoreTitle, BorderLayout.NORTH);
        restoreCard.add(restoreDesc, BorderLayout.CENTER);
        restoreCard.add(btnRestore, BorderLayout.SOUTH);

        panel.add(backupCard);
        panel.add(restoreCard);

        return panel;
    }

    private JPanel createStatCard(String titleText, String valueText, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        card.setPreferredSize(new Dimension(220, 80));

        JLabel title = new JLabel(titleText, SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 9));
        title.setForeground(new Color(255, 255, 255, 200));

        JLabel value = new JLabel(valueText, SwingConstants.LEFT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 20));
        value.setForeground(Color.WHITE);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        card.putClientProperty("valueLabel", value);
        return card;
    }

    private void refreshData() {
        // Stats
        int studCount = studentDAO.getAllStudents().size();
        int instCount = getInstructorCount();
        totalStudentsLabel.setText(String.valueOf(studCount));
        totalInstructorsLabel.setText(String.valueOf(instCount));

        dbEngineLabel.setText("Database Engine: " + (DBConnection.isEmbedded() ? "H2 Embedded" : "MySQL Server Connection"));
        logSizeLabel.setText("Audit Log Count: " + userDAO.getLogCount());

        // Logs
        List<LogEntry> logs = getAuditLogs();
        DefaultTableModel model = (DefaultTableModel) logsTable.getModel();
        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (LogEntry l : logs) {
            model.addRow(new Object[]{l.id, l.timestamp.format(fmt), l.email, l.activity, l.details});
        }
    }

    private int getInstructorCount() {
        String sql = "SELECT COUNT(*) FROM instructors";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            Logger.error("Failed to query instructors count", e);
        }
        return 0;
    }

    private List<LogEntry> getAuditLogs() {
        List<LogEntry> list = new ArrayList<>();
        String sql = "SELECT * FROM logs ORDER BY timestamp DESC LIMIT 50";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LogEntry l = new LogEntry();
                l.id = rs.getString("id");
                l.timestamp = rs.getTimestamp("timestamp").toLocalDateTime();
                l.email = rs.getString("user_email");
                l.activity = rs.getString("activity");
                l.details = rs.getString("details");
                list.add(l);
            }
        } catch (Exception e) {
            Logger.error("Failed to query audit logs", e);
        }
        return list;
    }

    private void handleLogout() {
        AuthService.getInstance().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private static class LogEntry {
        String id;
        LocalDateTime timestamp;
        String email;
        String activity;
        String details;
    }
}
