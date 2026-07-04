package view.student;

import dao.QuestionDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import model.Question;
import model.Quiz;
import model.Student;
import security.AntiCheatingManager;
import service.QuizService;

public class ExamFrame extends JFrame {
    private final Student student;
    private final Quiz quiz;
    private final StudentDashboard parentDashboard;
    private final String attemptId;
    
    private final List<Question> questions;
    private final Map<String, String> answers = new HashMap<>(); // questionId -> studentAnswer
    private final Map<String, Boolean> bookmarks = new HashMap<>(); // questionId -> isBookmarked
    
    private int currentQuestionIndex = 0;
    private int timeRemainingSeconds;
    private Timer examTimer;
    private final AntiCheatingManager cheatingManager = new AntiCheatingManager();

    // UI Components
    private JLabel timerLabel;
    private JLabel questionLabel;
    private JLabel pointsLabel;
    private JPanel questionContentPanel;
    private JPanel navigationPanel;
    private JButton btnPrev;
    private JButton btnNext;
    private JButton btnBookmark;

    public ExamFrame(Student student, Quiz quiz, StudentDashboard parentDashboard) {
        this.student = student;
        this.quiz = quiz;
        this.parentDashboard = parentDashboard;
        this.attemptId = UUID.randomUUID().toString();
        
        // Fetch questions
        this.questions = new QuestionDAO().getQuestionsByQuizId(quiz.getId());
        if (quiz.isShuffleQuestions()) {
            java.util.Collections.shuffle(this.questions);
        }

        this.timeRemainingSeconds = quiz.getDurationMinutes() * 60;
        
        // Strict Full-Screen
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(new Color(248, 250, 252));
        
        setupLayout();
        startTimer();
        
        // Start Anti-Cheating Monitoring
        cheatingManager.startMonitoring(this, attemptId, 
            () -> {
                // Warning callback
            }, 
            () -> {
                // Auto-submit callback
                submitExamSilently();
            }
        );

        loadQuestion(0);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header Panel (Title, Timer, Submit Button)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(79, 70, 229));
        header.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        JLabel titleLbl = new JLabel(quiz.getTitle().toUpperCase() + " - ASSESSMENT CONSOLE", SwingConstants.LEFT);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(Color.WHITE);
        header.add(titleLbl, BorderLayout.WEST);

        timerLabel = new JLabel("TIME REMAINING: 00:00:00", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        timerLabel.setForeground(new Color(254, 240, 138));
        header.add(timerLabel, BorderLayout.CENTER);

        JButton btnSubmit = new JButton("FINISH & SUBMIT");
        btnSubmit.setBackground(new Color(239, 68, 68));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSubmit.addActionListener(e -> confirmSubmit());
        header.add(btnSubmit, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Center Content Panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        centerPanel.setBackground(new Color(248, 250, 252));

        // Question Details Panel
        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setBackground(new Color(248, 250, 252));
        questionLabel = new JLabel("Question 1", SwingConstants.LEFT);
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pointsLabel = new JLabel("Points: 1", SwingConstants.RIGHT);
        pointsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailHeader.add(questionLabel, BorderLayout.WEST);
        detailHeader.add(pointsLabel, BorderLayout.EAST);
        centerPanel.add(detailHeader, BorderLayout.NORTH);

        // Dynamic Question Body Card Panel
        questionContentPanel = new JPanel(new BorderLayout());
        questionContentPanel.setBackground(Color.WHITE);
        questionContentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        centerPanel.add(questionContentPanel, BorderLayout.CENTER);

        // Navigation Footer Panel
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(248, 250, 252));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JPanel navBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navBtns.setBackground(new Color(248, 250, 252));
        btnPrev = new JButton("◀ PREVIOUS");
        btnPrev.addActionListener(e -> loadQuestion(currentQuestionIndex - 1));
        btnNext = new JButton("NEXT ▶");
        btnNext.addActionListener(e -> loadQuestion(currentQuestionIndex + 1));
        btnBookmark = new JButton("⭐ MARK FOR REVIEW");
        btnBookmark.addActionListener(e -> toggleBookmark());

        navBtns.add(btnPrev);
        navBtns.add(btnNext);
        navBtns.add(btnBookmark);
        footerPanel.add(navBtns, BorderLayout.WEST);

        add(centerPanel, BorderLayout.CENTER);

        // Left Panel: Navigation Index Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(226, 232, 240)));

        JLabel sidebarTitle = new JLabel("QUESTION PROGRESS", SwingConstants.CENTER);
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sidebarTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        sidebar.add(sidebarTitle, BorderLayout.NORTH);

        navigationPanel = new JPanel(new GridLayout(0, 4, 8, 8));
        navigationPanel.setBackground(Color.WHITE);
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        sidebar.add(new JScrollPane(navigationPanel), BorderLayout.CENTER);

        add(sidebar, BorderLayout.EAST);
    }

    private void startTimer() {
        examTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeRemainingSeconds--;
                updateTimerLabel();

                if (timeRemainingSeconds <= 0) {
                    examTimer.stop();
                    JOptionPane.showMessageDialog(ExamFrame.this, 
                        "Time limit reached! Your assessment is being submitted automatically.", 
                        "Time Up", 
                        JOptionPane.INFORMATION_MESSAGE);
                    submitExamSilently();
                }
            }
        });
        examTimer.start();
    }

    private void updateTimerLabel() {
        int h = timeRemainingSeconds / 3600;
        int m = (timeRemainingSeconds % 3600) / 60;
        int s = timeRemainingSeconds % 60;
        timerLabel.setText(String.format("TIME REMAINING: %02d:%02d:%02d", h, m, s));
    }

    private void loadQuestion(int index) {
        if (index < 0 || index >= questions.size()) return;
        
        // Save current question answer before switching
        saveCurrentAnswer();

        currentQuestionIndex = index;
        Question q = questions.get(index);
        
        questionLabel.setText("Question " + (index + 1) + " (Type: " + q.getType() + ")");
        pointsLabel.setText("Weight: " + q.getPoints() + " Point" + (q.getPoints() > 1 ? "s" : ""));

        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < questions.size() - 1);
        
        // Update bookmark button state
        boolean isBookmarked = bookmarks.getOrDefault(q.getId(), false);
        btnBookmark.setText(isBookmarked ? "⭐ BOOKMARKED" : "⭐ MARK FOR REVIEW");
        btnBookmark.setBackground(isBookmarked ? new Color(254, 240, 138) : null);

        // Build question content pane
        questionContentPanel.removeAll();
        
        JPanel body = new JPanel(new BorderLayout(10, 15));
        body.setBackground(Color.WHITE);

        JTextArea qText = new JTextArea(q.getText());
        qText.setFont(new Font("Segoe UI", Font.BOLD, 15));
        qText.setLineWrap(true);
        qText.setWrapStyleWord(true);
        qText.setEditable(false);
        qText.setBorder(null);
        qText.setBackground(Color.WHITE);
        body.add(qText, BorderLayout.NORTH);

        // Options inputs panel
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setLayout(new GridLayout(0, 1, 10, 10));

        String savedAns = answers.get(q.getId());

        switch (q.getType()) {
            case "MCQ", "TRUE_FALSE", "IMAGE" -> {
                ButtonGroup group = new ButtonGroup();
                List<String> options = q.getOptions();
                if (quiz.isShuffleOptions()) {
                    // Shuffling option display
                    options = new ArrayList<>(options);
                    java.util.Collections.shuffle(options);
                }
                for (String opt : options) {
                    JRadioButton rb = new JRadioButton(opt);
                    rb.setBackground(Color.WHITE);
                    rb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    if (opt.equals(savedAns)) {
                        rb.setSelected(true);
                    }
                    group.add(rb);
                    inputPanel.add(rb);
                }
            }
            case "MULTIPLE_CORRECT" -> {
                List<String> savedList = new ArrayList<>();
                if (savedAns != null) {
                    try {
                        savedList = new com.google.gson.Gson().fromJson(savedAns, new com.google.gson.reflect.TypeToken<List<String>>(){}.getType());
                    } catch (Exception e) {}
                }
                for (String opt : q.getOptions()) {
                    JCheckBox cb = new JCheckBox(opt);
                    cb.setBackground(Color.WHITE);
                    cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    if (savedList != null && savedList.contains(opt)) {
                        cb.setSelected(true);
                    }
                    inputPanel.add(cb);
                }
            }
            case "FILL_IN_THE_BLANKS" -> {
                JTextField txt = new JTextField(savedAns != null ? savedAns : "");
                txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                inputPanel.add(txt);
            }
            case "DESCRIPTIVE" -> {
                JTextArea area = new JTextArea(savedAns != null ? savedAns : "");
                area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                JScrollPane sp = new JScrollPane(area);
                sp.setPreferredSize(new Dimension(0, 160));
                inputPanel.add(sp);
            }
            case "CODE" -> {
                JLabel codeSnippetLabel = new JLabel("Given Code Context:");
                codeSnippetLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                inputPanel.add(codeSnippetLabel);
                
                JTextArea codeSnippet = new JTextArea(q.getCodeSnippet() != null ? q.getCodeSnippet() : "");
                codeSnippet.setFont(new Font("Consolas", Font.PLAIN, 12));
                codeSnippet.setBackground(new Color(245, 247, 250));
                codeSnippet.setEditable(false);
                JScrollPane codeSp = new JScrollPane(codeSnippet);
                codeSp.setPreferredSize(new Dimension(0, 100));
                inputPanel.add(codeSp);

                JLabel codeEditLabel = new JLabel("Write Your Code Implementation:");
                codeEditLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                inputPanel.add(codeEditLabel);

                JTextArea area = new JTextArea(savedAns != null ? savedAns : "");
                area.setFont(new Font("Consolas", Font.PLAIN, 13));
                JScrollPane sp = new JScrollPane(area);
                sp.setPreferredSize(new Dimension(0, 120));
                inputPanel.add(sp);
            }
            case "MATCHING" -> {
                Map<String, String> savedMap = new HashMap<>();
                if (savedAns != null) {
                    try {
                        savedMap = new com.google.gson.Gson().fromJson(savedAns, new com.google.gson.reflect.TypeToken<Map<String, String>>(){}.getType());
                    } catch (Exception e) {}
                }
                
                Map<String, String> pairs = q.getMatchingPairs();
                inputPanel.setLayout(new GridLayout(0, 2, 10, 10));
                for (String left : pairs.keySet()) {
                    JLabel lblLeft = new JLabel(left, SwingConstants.RIGHT);
                    lblLeft.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    
                    JTextField valField = new JTextField(savedMap.getOrDefault(left, ""));
                    valField.putClientProperty("JTextField.placeholderText", "Match details...");
                    valField.setName(left); // set name to left column item
                    
                    inputPanel.add(lblLeft);
                    inputPanel.add(valField);
                }
            }
        }

        body.add(inputPanel, BorderLayout.CENTER);
        questionContentPanel.add(body, BorderLayout.CENTER);
        
        questionContentPanel.revalidate();
        questionContentPanel.repaint();

        rebuildSidebarIndices();
    }

    private void saveCurrentAnswer() {
        if (questions.isEmpty()) return;
        Question q = questions.get(currentQuestionIndex);
        
        JPanel center = (JPanel) questionContentPanel.getComponent(0);
        JPanel inputPanel = (JPanel) center.getComponent(1);

        switch (q.getType()) {
            case "MCQ", "TRUE_FALSE", "IMAGE" -> {
                String selected = "";
                for (int i = 0; i < inputPanel.getComponentCount(); i++) {
                    JRadioButton rb = (JRadioButton) inputPanel.getComponent(i);
                    if (rb.isSelected()) {
                        selected = rb.getText();
                        break;
                    }
                }
                if (!selected.isEmpty()) {
                    answers.put(q.getId(), selected);
                }
            }
            case "MULTIPLE_CORRECT" -> {
                List<String> checked = new ArrayList<>();
                for (int i = 0; i < inputPanel.getComponentCount(); i++) {
                    JCheckBox cb = (JCheckBox) inputPanel.getComponent(i);
                    if (cb.isSelected()) {
                        checked.add(cb.getText());
                    }
                }
                if (!checked.isEmpty()) {
                    answers.put(q.getId(), new com.google.gson.Gson().toJson(checked));
                } else {
                    answers.remove(q.getId());
                }
            }
            case "FILL_IN_THE_BLANKS" -> {
                JTextField txt = (JTextField) inputPanel.getComponent(0);
                String val = txt.getText().trim();
                if (!val.isEmpty()) {
                    answers.put(q.getId(), val);
                } else {
                    answers.remove(q.getId());
                }
            }
            case "DESCRIPTIVE" -> {
                JScrollPane sp = (JScrollPane) inputPanel.getComponent(0);
                JTextArea area = (JTextArea) sp.getViewport().getView();
                String val = area.getText().trim();
                if (!val.isEmpty()) {
                    answers.put(q.getId(), val);
                } else {
                    answers.remove(q.getId());
                }
            }
            case "CODE" -> {
                JScrollPane sp = (JScrollPane) inputPanel.getComponent(3);
                JTextArea area = (JTextArea) sp.getViewport().getView();
                String val = area.getText().trim();
                if (!val.isEmpty()) {
                    answers.put(q.getId(), val);
                } else {
                    answers.remove(q.getId());
                }
            }
            case "MATCHING" -> {
                Map<String, String> userMap = new HashMap<>();
                for (int i = 0; i < inputPanel.getComponentCount(); i++) {
                    java.awt.Component comp = inputPanel.getComponent(i);
                    if (comp instanceof JTextField tf) {
                        String key = tf.getName();
                        String val = tf.getText().trim();
                        if (!val.isEmpty()) {
                            userMap.put(key, val);
                        }
                    }
                }
                if (!userMap.isEmpty()) {
                    answers.put(q.getId(), new com.google.gson.Gson().toJson(userMap));
                } else {
                    answers.remove(q.getId());
                }
            }
        }
    }

    private void toggleBookmark() {
        Question q = questions.get(currentQuestionIndex);
        boolean val = !bookmarks.getOrDefault(q.getId(), false);
        bookmarks.put(q.getId(), val);
        btnBookmark.setText(val ? "⭐ BOOKMARKED" : "⭐ MARK FOR REVIEW");
        btnBookmark.setBackground(val ? new Color(254, 240, 138) : null);
        rebuildSidebarIndices();
    }

    private void rebuildSidebarIndices() {
        navigationPanel.removeAll();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            JButton btn = new JButton(String.valueOf(i + 1));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btn.setPreferredSize(new Dimension(42, 42));

            boolean isBookmarked = bookmarks.getOrDefault(q.getId(), false);
            boolean isAnswered = answers.containsKey(q.getId());

            if (i == currentQuestionIndex) {
                btn.setBackground(new Color(79, 70, 229)); // Active Indigo
                btn.setForeground(Color.WHITE);
            } else if (isBookmarked) {
                btn.setBackground(new Color(254, 240, 138)); // Amber/Yellow
                btn.setForeground(Color.BLACK);
            } else if (isAnswered) {
                btn.setBackground(new Color(16, 185, 129)); // Green
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(241, 245, 249)); // Gray
                btn.setForeground(Color.DARK_GRAY);
            }

            final int index = i;
            btn.addActionListener(e -> loadQuestion(index));
            navigationPanel.add(btn);
        }
        navigationPanel.revalidate();
        navigationPanel.repaint();
    }

    private void confirmSubmit() {
        saveCurrentAnswer();
        int unanswered = questions.size() - answers.size();
        
        String msg = "Are you sure you want to finish and submit the assessment?";
        if (unanswered > 0) {
            msg += "\nWARNING: You have " + unanswered + " unanswered question(s)!";
        }

        int choice = JOptionPane.showConfirmDialog(this, msg, "Confirm Submission", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            submitExam();
        }
    }

    private void submitExamSilently() {
        saveCurrentAnswer();
        submitExam();
    }

    private void submitExam() {
        cheatingManager.stopMonitoring();
        if (examTimer != null) examTimer.stop();

        int secondsTaken = (quiz.getDurationMinutes() * 60) - timeRemainingSeconds;

        QuizService.getInstance().submitQuiz(
            student.getId(), 
            quiz.getId(), 
            answers, 
            secondsTaken, 
            cheatingManager.getViolationsCount()
        );

        JOptionPane.showMessageDialog(this, "Your assessment has been submitted successfully!", "Quiz Submitted", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        parentDashboard.refreshData();
        parentDashboard.setVisible(true);
    }
}
