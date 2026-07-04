package model;

import java.time.LocalDateTime;

public class Quiz {
    private String id;
    private String title;
    private String description;
    private int durationMinutes;
    private int passingMarks;
    private double negativeMarkingWeight; // e.g. 0.25
    private boolean shuffleQuestions;
    private boolean shuffleOptions;
    private int attemptsAllowed;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean isPublished;
    private boolean practiceMode;
    private boolean competitiveMode;

    public Quiz() {}

    public Quiz(String id, String title, String description, int durationMinutes, int passingMarks) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.passingMarks = passingMarks;
        this.attemptsAllowed = 1;
        this.isPublished = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getPassingMarks() { return passingMarks; }
    public void setPassingMarks(int passingMarks) { this.passingMarks = passingMarks; }

    public double getNegativeMarkingWeight() { return negativeMarkingWeight; }
    public void setNegativeMarkingWeight(double negativeMarkingWeight) { this.negativeMarkingWeight = negativeMarkingWeight; }

    public boolean isShuffleQuestions() { return shuffleQuestions; }
    public void setShuffleQuestions(boolean shuffleQuestions) { this.shuffleQuestions = shuffleQuestions; }

    public boolean isShuffleOptions() { return shuffleOptions; }
    public void setShuffleOptions(boolean shuffleOptions) { this.shuffleOptions = shuffleOptions; }

    public int getAttemptsAllowed() { return attemptsAllowed; }
    public void setAttemptsAllowed(int attemptsAllowed) { this.attemptsAllowed = attemptsAllowed; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public boolean isPublished() { return isPublished; }
    public void setPublished(boolean published) { isPublished = published; }

    public boolean isPracticeMode() { return practiceMode; }
    public void setPracticeMode(boolean practiceMode) { this.practiceMode = practiceMode; }

    public boolean isCompetitiveMode() { return competitiveMode; }
    public void setCompetitiveMode(boolean competitiveMode) { this.competitiveMode = competitiveMode; }
}
