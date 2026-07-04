package model;

import java.time.LocalDateTime;

public class QuizAttempt {
    private String id;
    private String userId;
    private String quizId;
    private double score;
    private double percentage;
    private String passFail; // PASS, FAIL
    private LocalDateTime dateAttempted;
    private int durationSeconds;
    private int correctCount;
    private int wrongCount;
    private int unattemptedCount;
    private double negativeMarks;
    private int cheatingViolations;
    private String answersJson; // Maps questionId -> answer string/list in JSON

    public QuizAttempt() {}

    public QuizAttempt(String id, String userId, String quizId) {
        this.id = id;
        this.userId = userId;
        this.quizId = quizId;
        this.dateAttempted = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public String getPassFail() { return passFail; }
    public void setPassFail(String passFail) { this.passFail = passFail; }

    public LocalDateTime getDateAttempted() { return dateAttempted; }
    public void setDateAttempted(LocalDateTime dateAttempted) { this.dateAttempted = dateAttempted; }

    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }

    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }

    public int getWrongCount() { return wrongCount; }
    public void setWrongCount(int wrongCount) { this.wrongCount = wrongCount; }

    public int getUnattemptedCount() { return unattemptedCount; }
    public void setUnattemptedCount(int unattemptedCount) { this.unattemptedCount = unattemptedCount; }

    public double getNegativeMarks() { return negativeMarks; }
    public void setNegativeMarks(double negativeMarks) { this.negativeMarks = negativeMarks; }

    public int getCheatingViolations() { return cheatingViolations; }
    public void setCheatingViolations(int cheatingViolations) { this.cheatingViolations = cheatingViolations; }

    public String getAnswersJson() { return answersJson; }
    public void setAnswersJson(String answersJson) { this.answersJson = answersJson; }
}
