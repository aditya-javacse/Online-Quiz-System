package view.student;

import dao.QuizAttemptDAO;
import dao.QuizDAO;
import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.Quiz;
import model.QuizAttempt;
import model.Student;
import reports.ReportGenerator;
import ai.AIService;
import service.AuthService;
import service.GamificationService;
import view.components.CustomChart;
import view.LoginFrame;
import java.util.LinkedHashMap;

public class StudentDashboard extends JFrame {
    private final Student student;
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    private JTable quizTable;
    private JTable historyTable;
    private JLabel xpLabel;
    private JLabel streakLabel;
    private JPanel badgesPanel;
    private JPanel recsPanel;
    private CustomChart trendChart;

    public StudentDashboard(Student student) {
        this.student = student;
        setTitle("Student Dashboard - " + student.getName());
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("OVERVIEW", setupOverviewTab());
        tabs.addTab("AVAILABLE QUIZZES", setupQuizzesTab());
        tabs.addTab("HISTORY & CERTIFICATES", setupHistoryTab());

        add(tabs);

        // Load initial data
        refreshData();
    }

    private JPanel setupOverviewTab() {
        JPanel overview = new JPanel(new BorderLayout(15, 15));
        overview.setBackground(new Color(248, 250, 252));
        overview.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Status Header Panel
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        topPanel.setBackground(new Color(248, 250, 252));

        JPanel xpCard = createStatCard("TOTAL EXPERIENCE POINTS", "0 XP", new Color(79, 70, 229));
        xpLabel = (JLabel) xpCard.getClientProperty("valueLabel");
        
        JPanel streakCard = createStatCard("ACTIVE QUIZ STREAK", "0 Days 🔥", new Color(245, 158, 11));
        streakLabel = (JLabel) streakCard.getClientProperty("valueLabel");

        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setBackground(Color.WHITE);
        logoutPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        JLabel userLbl = new JLabel("Welcome, " + student.getName(), SwingConstants.CENTER);
        userLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JButton logoutBtn = new JButton("LOG OUT");
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> handleLogout());
        logoutPanel.add(userLbl, BorderLayout.CENTER);
        logoutPanel.add(logoutBtn, BorderLayout.SOUTH);

        topPanel.add(xpCard);
        topPanel.add(streakCard);
        topPanel.add(logoutPanel);
        overview.add(topPanel, BorderLayout.NORTH);

        // Center Panel with Analytics and Badges
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBackground(new Color(248, 250, 252));

        // Left Panel: Trend Chart
        JPanel chartCard = new JPanel(new BorderLayout());
        chartCard.setBackground(Color.WHITE);
        chartCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        JLabel chartTitle = new JLabel("Performance Score Trend", SwingConstants.LEFT);
        chartTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chartTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        trendChart = new CustomChart();
        trendChart.setType(CustomChart.Type.LINE);
        
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(trendChart, BorderLayout.CENTER);
        centerPanel.add(chartCard);

        // Right Panel: Gamification Badges & Recommendations
        JPanel rightCol = new JPanel(new GridLayout(2, 1, 0, 15));
        rightCol.setBackground(new Color(248, 250, 252));

        // Badges
        JPanel badgeCard = new JPanel(new BorderLayout());
        badgeCard.setBackground(Color.WHITE);
        badgeCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        JLabel badgeTitle = new JLabel("Achievements / Badges Unlocked", SwingConstants.LEFT);
        badgeTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        badgesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        badgesPanel.setBackground(Color.WHITE);

        badgeCard.add(badgeTitle, BorderLayout.NORTH);
        badgeCard.add(new JScrollPane(badgesPanel), BorderLayout.CENTER);
        rightCol.add(badgeCard);

        // AI Recommendations
        JPanel recCard = new JPanel(new BorderLayout());
        recCard.setBackground(Color.WHITE);
        recCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        JLabel recTitle = new JLabel("AI Topic Recommendations", SwingConstants.LEFT);
        recTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        recsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        recsPanel.setBackground(Color.WHITE);

        recCard.add(recTitle, BorderLayout.NORTH);
        recCard.add(new JScrollPane(recsPanel), BorderLayout.CENTER);
        rightCol.add(recCard);

        centerPanel.add(rightCol);
        overview.add(centerPanel, BorderLayout.CENTER);

        return overview;
    }

    private JPanel setupQuizzesTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("AVAILABLE QUIZZES FOR ASSESSMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        String[] headers = {"Quiz ID", "Title", "Description", "Duration (Min)", "Pass Mark"};
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        quizTable = new JTable(model);
        panel.add(new JScrollPane(quizTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btnStart = new JButton("START SELECTED ASSESSMENT");
        btnStart.setBackground(new Color(79, 70, 229));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnStart.addActionListener(e -> handleStartQuiz());
        footer.add(btnStart);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel setupHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("YOUR PERFORMANCE HISTORY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        String[] headers = {"Attempt ID", "Quiz ID", "Score", "Percentage", "Result", "Cheats", "Date Attempted"};
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(model);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btnCert = new JButton("DOWNLOAD EXCELLENCE CERTIFICATE");
        btnCert.setBackground(new Color(16, 185, 129));
        btnCert.setForeground(Color.WHITE);
        btnCert.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCert.addActionListener(e -> handleDownloadCertificate());
        footer.add(btnCert);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(String titleText, String valueText, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        card.setPreferredSize(new Dimension(220, 90));

        JLabel title = new JLabel(titleText, SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 10));
        title.setForeground(new Color(255, 255, 255, 200));

        JLabel value = new JLabel(valueText, SwingConstants.LEFT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(Color.WHITE);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        card.putClientProperty("valueLabel", value);
        return card;
    }

    public void refreshData() {
        // Reload Student Profile
        Student updated = studentDAO.getStudentById(student.getId());
        if (updated != null) {
            student.setXp(updated.getXp());
            student.setStreak(updated.getStreak());
            student.setLastStreakDate(updated.getLastStreakDate());
        }

        xpLabel.setText(student.getXp() + " XP");
        streakLabel.setText(student.getStreak() + " Days 🔥");

        // Load Available Quizzes
        List<Quiz> quizzes = quizDAO.getPublishedQuizzes();
        DefaultTableModel quizModel = (DefaultTableModel) quizTable.getModel();
        quizModel.setRowCount(0);
        for (Quiz q : quizzes) {
            quizModel.addRow(new Object[]{q.getId(), q.getTitle(), q.getDescription(), q.getDurationMinutes(), q.getPassingMarks()});
        }

        // Load Attempts History
        List<QuizAttempt> attempts = attemptDAO.getAttemptsByUserId(student.getId());
        DefaultTableModel historyModel = (DefaultTableModel) historyTable.getModel();
        historyModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        Map<String, Double> trendData = new LinkedHashMap<>();
        int count = 1;

        for (QuizAttempt qa : attempts) {
            historyModel.addRow(new Object[]{
                qa.getId(), qa.getQuizId(), qa.getScore(), 
                String.format("%.1f%%", qa.getPercentage()), qa.getPassFail(), 
                qa.getCheatingViolations(), qa.getDateAttempted().format(dtf)
            });

            // Trend chart (take last 5 attempts)
            if (count <= 6) {
                trendData.put("Attempt " + count, qa.getPercentage());
                count++;
            }
        }
        
        if (trendData.isEmpty()) {
            trendData.put("Start", 0.0);
        }
        trendChart.setData(trendData);

        // Load Badges
        List<String> badges = GamificationService.getInstance().getBadgesByUserId(student.getId());
        badgesPanel.removeAll();
        for (String b : badges) {
            JLabel badgeLabel = new JLabel("🏅 " + b);
            badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            badgeLabel.setForeground(new Color(139, 92, 246));
            badgeLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            badgesPanel.add(badgeLabel);
        }
        badgesPanel.revalidate();
        badgesPanel.repaint();

        // Load AI Recommendations
        List<String> recs = AIService.getInstance().getRecommendations(student.getId());
        recsPanel.removeAll();
        for (String r : recs) {
            JLabel label = new JLabel("<html><body style='width: 320px;'>" + r + "</body></html>");
            label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            label.setForeground(Color.DARK_GRAY);
            label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));
            recsPanel.add(label);
        }
        recsPanel.revalidate();
        recsPanel.repaint();
    }

    private void handleStartQuiz() {
        int selected = quizTable.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a quiz first.", "Start Exam", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String quizId = (String) quizTable.getValueAt(selected, 0);
        Quiz quiz = quizDAO.getQuizById(quizId);
        
        int choice = JOptionPane.showConfirmDialog(this, 
            "WARNING: This assessment enforces full-screen monitoring and tab cheating restrictions. \n" +
            "Ensure you do not switch windows or tabs once the exam starts. Do you want to proceed?", 
            "Launch Assessment Console", 
            JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            setVisible(false);
            ExamFrame exam = new ExamFrame(student, quiz, this);
            exam.setVisible(true);
        }
    }

    private void handleDownloadCertificate() {
        int selected = historyTable.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Please select an attempt row from the history first.", "Download Certificate", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) historyTable.getValueAt(selected, 4);
        if (!"PASS".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Certificate is only available for assessments you passed successfully.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String attemptId = (String) historyTable.getValueAt(selected, 0);
        String quizId = (String) historyTable.getValueAt(selected, 1);
        double percentage = Double.parseDouble(((String) historyTable.getValueAt(selected, 3)).replace("%", ""));
        
        Quiz quiz = quizDAO.getQuizById(quizId);
        String quizTitle = quiz != null ? quiz.getTitle() : "Online Quiz System Assessment";

        String grade = service.QuizService.calculateGrade(percentage);
        String destPath = "exports/Certificate_" + student.getName().replace(" ", "_") + "_" + attemptId.substring(0, 8) + ".pdf";

        boolean ok = ReportGenerator.generateCertificate(student.getName(), quizTitle, percentage, grade, destPath);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Certificate PDF successfully generated and saved to:\n" + destPath, "Download Complete", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to write PDF certificate.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        AuthService.getInstance().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
