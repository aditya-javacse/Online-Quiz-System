package view.instructor;

import ai.AIService;
import analytics.AnalyticsService;
import dao.QuestionDAO;
import dao.QuizAttemptDAO;
import dao.QuizDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.Instructor;
import model.Question;
import model.Quiz;
import model.QuizAttempt;
import reports.ReportGenerator;
import service.AuthService;
import view.components.CustomChart;
import view.LoginFrame;

public class InstructorDashboard extends JFrame {
    private final Instructor instructor;
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();

    private JTable quizTable;
    private JTable questionTable;
    private JTable analyticsTable;

    // Stat labels
    private JLabel totalQuizzesLabel;
    private JLabel totalQuestionsLabel;

    // Analytics Chart
    private CustomChart analyticsChart;
    private JLabel highestScoreLbl;
    private JLabel averageScoreLbl;
    private JLabel passPctLbl;

    public InstructorDashboard(Instructor instructor) {
        this.instructor = instructor;
        setTitle("Instructor Management Console - " + instructor.getName());
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("QUIZZES & ANALYTICS", setupQuizTab());
        tabs.addTab("QUESTION BANK EDITOR", setupQuestionTab());
        tabs.addTab("AI MCQ GENERATOR", setupAITab());

        add(tabs);

        refreshData();
    }

    private JPanel setupQuizTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Stats Header
        JPanel statsHeader = new JPanel(new GridLayout(1, 3, 15, 0));
        statsHeader.setBackground(new Color(248, 250, 252));
        
        JPanel card1 = createStatCard("TOTAL CREATED QUIZZES", "0", new Color(79, 70, 229));
        totalQuizzesLabel = (JLabel) card1.getClientProperty("valueLabel");
        
        JPanel card2 = createStatCard("QUESTION BANK CAPACITY", "0 Items", new Color(16, 185, 129));
        totalQuestionsLabel = (JLabel) card2.getClientProperty("valueLabel");

        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setBackground(Color.WHITE);
        logoutPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel welcome = new JLabel("Welcome, " + instructor.getName(), SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton logoutBtn = new JButton("LOG OUT");
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> handleLogout());
        logoutPanel.add(welcome, BorderLayout.CENTER);
        logoutPanel.add(logoutBtn, BorderLayout.SOUTH);

        statsHeader.add(card1);
        statsHeader.add(card2);
        statsHeader.add(logoutPanel);
        panel.add(statsHeader, BorderLayout.NORTH);

        // Center Split (List of quizzes / Analytics overview)
        JPanel center = new JPanel(new GridLayout(1, 2, 15, 0));
        center.setBackground(new Color(248, 250, 252));

        // Left Col: Quiz List
        JPanel leftCol = new JPanel(new BorderLayout(10, 10));
        leftCol.setBackground(Color.WHITE);
        leftCol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        JLabel listTitle = new JLabel("Your Quizzes", SwingConstants.LEFT);
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        leftCol.add(listTitle, BorderLayout.NORTH);

        String[] headers = {"ID", "Title", "Duration", "Passing Marks", "Status"};
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        quizTable = new JTable(model);
        leftCol.add(new JScrollPane(quizTable), BorderLayout.CENTER);

        JPanel quizActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        quizActions.setBackground(Color.WHITE);
        JButton btnCreate = new JButton("CREATE QUIZ");
        btnCreate.setBackground(new Color(79, 70, 229));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.addActionListener(e -> showCreateQuizDialog());
        
        JButton btnPublish = new JButton("PUBLISH / SHIFT");
        btnPublish.addActionListener(e -> toggleQuizPublish());

        JButton btnStats = new JButton("VIEW ANALYTICS");
        btnStats.setBackground(new Color(16, 185, 129));
        btnStats.setForeground(Color.WHITE);
        btnStats.addActionListener(e -> handleViewAnalytics());

        quizActions.add(btnCreate);
        quizActions.add(btnPublish);
        quizActions.add(btnStats);
        leftCol.add(quizActions, BorderLayout.SOUTH);
        center.add(leftCol);

        // Right Col: Analytics display card
        JPanel rightCol = new JPanel(new BorderLayout(10, 10));
        rightCol.setBackground(Color.WHITE);
        rightCol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        JLabel graphTitle = new JLabel("Class Performance Analytics", SwingConstants.LEFT);
        graphTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rightCol.add(graphTitle, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.setBackground(Color.WHITE);
        highestScoreLbl = new JLabel("Highest: --", SwingConstants.CENTER);
        highestScoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        averageScoreLbl = new JLabel("Avg Score: --", SwingConstants.CENTER);
        averageScoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passPctLbl = new JLabel("Pass Rate: --", SwingConstants.CENTER);
        passPctLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        metrics.add(highestScoreLbl);
        metrics.add(averageScoreLbl);
        metrics.add(passPctLbl);
        
        analyticsChart = new CustomChart();
        analyticsChart.setType(CustomChart.Type.PIE);
        
        rightCol.add(metrics, BorderLayout.SOUTH);
        rightCol.add(analyticsChart, BorderLayout.CENTER);

        center.add(rightCol);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel setupQuestionTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel("QUESTION BANK MANAGER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.add(title, BorderLayout.WEST);

        JPanel importExport = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        importExport.setBackground(Color.WHITE);
        
        JButton btnImport = new JButton("IMPORT CSV");
        btnImport.addActionListener(e -> handleImportCSV());
        
        JButton btnExport = new JButton("EXPORT CSV");
        btnExport.addActionListener(e -> handleExportCSV());

        importExport.add(btnImport);
        importExport.add(btnExport);
        header.add(importExport, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        String[] headers = {"Question ID", "Quiz ID", "Question Text", "Type", "Difficulty", "Topic", "Points"};
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        questionTable = new JTable(model);
        panel.add(new JScrollPane(questionTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(Color.WHITE);

        JButton btnAdd = new JButton("ADD QUESTION");
        btnAdd.setBackground(new Color(79, 70, 229));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showAddQuestionDialog());

        JButton btnDelete = new JButton("DELETE QUESTION");
        btnDelete.setBackground(new Color(239, 68, 68));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> handleDeleteQuestion());

        actions.add(btnAdd);
        actions.add(btnDelete);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel setupAITab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBackground(Color.WHITE);

        JLabel lblInfo = new JLabel("Paste study notes or text paragraphs here. AI will extract sentences and automatically generate MCQs:");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        inputPanel.add(lblInfo, BorderLayout.NORTH);

        JTextArea notesArea = new JTextArea();
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(notesArea);
        inputPanel.add(sp, BorderLayout.CENTER);

        panel.add(inputPanel, BorderLayout.CENTER);

        // Control Panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setBackground(Color.WHITE);

        JLabel lblTargetQuiz = new JLabel("Target Quiz ID:");
        JTextField txtQuizId = new JTextField(12);

        JButton btnGen = new JButton("GENERATE AI QUESTIONS");
        btnGen.setBackground(new Color(139, 92, 246)); // Purple AI theme
        btnGen.setForeground(Color.WHITE);
        btnGen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGen.addActionListener(e -> {
            String text = notesArea.getText().trim();
            String qId = txtQuizId.getText().trim();
            if (text.isEmpty() || qId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both text prompts and Quiz ID targets are required.", "AI Generation Failure", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Quiz q = quizDAO.getQuizById(qId);
            if (q == null) {
                JOptionPane.showMessageDialog(this, "Quiz ID not found in database.", "Target Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<Question> generated = AIService.getInstance().generateMCQsFromText(text, qId);
            if (generated.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No valid assertions containing definitions ('is' statements) found in notes.", "Smart Extraction Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int count = 0;
            for (Question qn : generated) {
                boolean duplicate = AIService.getInstance().isDuplicate(qn, questionDAO.getQuestionsByQuizId(qId));
                if (!duplicate) {
                    questionDAO.insertQuestion(qn);
                    count++;
                }
            }

            JOptionPane.showMessageDialog(this, "AI processed successfully! Generated and inserted " + count + " new MCQs into quiz: " + q.getTitle(), "AI Generator Complete", JOptionPane.INFORMATION_MESSAGE);
            notesArea.setText("");
            refreshData();
        });

        controls.add(lblTargetQuiz);
        controls.add(txtQuizId);
        controls.add(btnGen);
        panel.add(controls, BorderLayout.SOUTH);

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
        List<Quiz> quizzes = quizDAO.getAllQuizzes();
        List<Question> questions = questionDAO.getAllQuestions();

        totalQuizzesLabel.setText(String.valueOf(quizzes.size()));
        totalQuestionsLabel.setText(questions.size() + " Items");

        // Quizzes Table
        DefaultTableModel qm = (DefaultTableModel) quizTable.getModel();
        qm.setRowCount(0);
        for (Quiz q : quizzes) {
            qm.addRow(new Object[]{q.getId(), q.getTitle(), q.getDurationMinutes() + " Mins", q.getPassingMarks() + " Pts", q.isPublished() ? "PUBLISHED" : "DRAFT"});
        }

        // Questions Table
        DefaultTableModel qn = (DefaultTableModel) questionTable.getModel();
        qn.setRowCount(0);
        for (Question q : questions) {
            qn.addRow(new Object[]{q.getId(), q.getQuizId(), q.getText(), q.getType(), q.getDifficulty(), q.getTopic(), q.getPoints()});
        }
    }

    private void showCreateQuizDialog() {
        JTextField txtTitle = new JTextField();
        JTextField txtDesc = new JTextField();
        JTextField txtDur = new JTextField("20");
        JTextField txtPass = new JTextField("12");
        JTextField txtNeg = new JTextField("0.25");
        JCheckBox chkShuffleQ = new JCheckBox("Shuffle Questions", true);
        JCheckBox chkShuffleO = new JCheckBox("Shuffle Options", true);
        JCheckBox chkCompetitive = new JCheckBox("Competitive Exam Mode", false);

        Object[] message = {
            "Quiz Title:", txtTitle,
            "Description:", txtDesc,
            "Duration (Minutes):", txtDur,
            "Passing Marks threshold:", txtPass,
            "Negative Marking penalty (e.g. 0.25):", txtNeg,
            "Settings:", chkShuffleQ, chkShuffleO, chkCompetitive
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Define New Quiz Configuration", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String title = txtTitle.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Quiz title cannot be blank.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Quiz q = new Quiz();
            q.setId(UUID.randomUUID().toString().substring(0, 8));
            q.setTitle(title);
            q.setDescription(txtDesc.getText().trim());
            q.setDurationMinutes(Integer.parseInt(txtDur.getText().trim()));
            q.setPassingMarks(Integer.parseInt(txtPass.getText().trim()));
            q.setNegativeMarkingWeight(Double.parseDouble(txtNeg.getText().trim()));
            q.setShuffleQuestions(chkShuffleQ.isSelected());
            q.setShuffleOptions(chkShuffleO.isSelected());
            q.setPublished(false);
            q.setCompetitiveMode(chkCompetitive.isSelected());

            quizDAO.insertQuiz(q);
            JOptionPane.showMessageDialog(this, "Quiz draft created successfully! ID: " + q.getId(), "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void toggleQuizPublish() {
        int selected = quizTable.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a quiz from table.", "Publish Quiz", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) quizTable.getValueAt(selected, 0);
        Quiz q = quizDAO.getQuizById(id);
        if (q != null) {
            q.setPublished(!q.isPublished());
            quizDAO.updateQuiz(q);
            JOptionPane.showMessageDialog(this, "Quiz status updated to: " + (q.isPublished() ? "PUBLISHED" : "DRAFT"), "Update Complete", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void handleViewAnalytics() {
        int selected = quizTable.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a quiz first.", "Quiz Analytics", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) quizTable.getValueAt(selected, 0);
        Quiz q = quizDAO.getQuizById(id);
        AnalyticsService.QuizStats stats = AnalyticsService.getInstance().getQuizStats(id);

        if (stats.attemptCount == 0) {
            JOptionPane.showMessageDialog(this, "No attempt history logged for this quiz yet.", "Analytics Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        highestScoreLbl.setText("Highest: " + stats.highestScore);
        averageScoreLbl.setText("Avg Score: " + String.format("%.1f", stats.averageScore));
        passPctLbl.setText("Pass Rate: " + String.format("%.0f%%", stats.passPercentage));

        Map<String, Double> chartData = new HashMap<>();
        chartData.put("PASSED", (double) stats.passCount);
        chartData.put("FAILED", (double) stats.failCount);
        analyticsChart.setData(chartData);
    }

    private void showAddQuestionDialog() {
        JTextField txtQuizId = new JTextField();
        JTextArea txtText = new JTextArea();
        txtText.setLineWrap(true);
        txtText.setWrapStyleWord(true);
        JScrollPane textSp = new JScrollPane(txtText);
        textSp.setPreferredSize(new Dimension(0, 50));
        JComboBox<String> comboType = new JComboBox<>(new String[]{"MCQ", "MULTIPLE_CORRECT", "TRUE_FALSE", "FILL_IN_THE_BLANKS", "DESCRIPTIVE", "CODE"});
        JComboBox<String> comboDiff = new JComboBox<>(new String[]{"EASY", "MEDIUM", "HARD"});
        JTextField txtTopic = new JTextField();
        JTextField txtPoints = new JTextField("1");
        JTextArea txtOptions = new JTextArea(); // Option rows split by comma
        txtOptions.putClientProperty("JTextArea.placeholderText", "Option A, Option B, Option C, Option D (separated by commas for MCQ/Multi)");
        JScrollPane optSp = new JScrollPane(txtOptions);
        optSp.setPreferredSize(new Dimension(0, 40));
        JTextField txtCorrect = new JTextField();
        txtCorrect.putClientProperty("JTextField.placeholderText", "Correct option text or keywords");

        Object[] message = {
            "Quiz ID:", txtQuizId,
            "Question text:", textSp,
            "Type:", comboType,
            "Difficulty:", comboDiff,
            "Topic/Module Name:", txtTopic,
            "Points weight:", txtPoints,
            "Answers Options (comma-delimited):", optSp,
            "Correct Answers (First correct option, or comma-separated keywords):", txtCorrect
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Question Details", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String quizId = txtQuizId.getText().trim();
            String text = txtText.getText().trim();
            if (quizId.isEmpty() || text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Quiz ID and text fields cannot be blank.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Question q = new Question();
            q.setId(UUID.randomUUID().toString().substring(0, 8));
            q.setQuizId(quizId);
            q.setText(text);
            q.setType((String) comboType.getSelectedItem());
            q.setDifficulty((String) comboDiff.getSelectedItem());
            q.setTopic(txtTopic.getText().trim());
            q.setPoints(Integer.parseInt(txtPoints.getText().trim()));

            // Setup options and correct list
            List<String> opts = new ArrayList<>();
            String rawOpts = txtOptions.getText().trim();
            if (!rawOpts.isEmpty()) {
                for (String o : rawOpts.split(",")) {
                    opts.add(o.trim());
                }
            }
            q.setOptions(opts);

            List<String> corr = new ArrayList<>();
            String rawCorr = txtCorrect.getText().trim();
            if (!rawCorr.isEmpty()) {
                for (String c : rawCorr.split(",")) {
                    corr.add(c.trim());
                }
            }
            q.setCorrectAnswers(corr);

            questionDAO.insertQuestion(q);
            JOptionPane.showMessageDialog(this, "Question inserted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void handleDeleteQuestion() {
        int selected = questionTable.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a question row from table first.", "Delete Question", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) questionTable.getValueAt(selected, 0);
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete question " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            questionDAO.deleteQuestion(id);
            JOptionPane.showMessageDialog(this, "Question deleted.", "Complete", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void handleImportCSV() {
        JFileChooser chooser = new JFileChooser();
        int returnVal = chooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            List<Question> imported = ReportGenerator.importQuestionsFromCSV(file.getAbsolutePath());
            if (imported.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No valid question records parsed from the selected CSV file.", "Import Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int count = 0;
            for (Question q : imported) {
                // Ensure target quiz exists in DB to prevent foreign key constraint fails
                if (quizDAO.getQuizById(q.getQuizId()) != null) {
                    questionDAO.insertQuestion(q);
                    count++;
                }
            }

            JOptionPane.showMessageDialog(this, "Successfully imported and loaded " + count + " new question(s)!", "Import Complete", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void handleExportCSV() {
        List<Question> list = questionDAO.getAllQuestions();
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Question bank is empty. Nothing to export.", "Export Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String destPath = "exports/QuestionBank_Export.csv";
        boolean ok = ReportGenerator.exportQuestionsToCSV(list, destPath);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Successfully exported question bank to:\n" + destPath, "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to write CSV file.", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        AuthService.getInstance().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
