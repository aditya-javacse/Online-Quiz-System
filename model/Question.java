package model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Question {
    private String id;
    private String quizId;
    private String text;
    private String type; // MCQ, MULTIPLE_CORRECT, TRUE_FALSE, FILL_IN_THE_BLANKS, DESCRIPTIVE, MATCHING, IMAGE, CODE
    private String difficulty; // EASY, MEDIUM, HARD
    private String topic;
    private int points;

    // Rich structures serialized as JSON in extra_data
    private List<String> options = new ArrayList<>();
    private List<String> correctAnswers = new ArrayList<>();
    private Map<String, String> matchingPairs = new HashMap<>(); // For MATCHING type
    private String imagePath; // For IMAGE type
    private String codeSnippet; // For CODE type

    public Question() {}

    public Question(String id, String quizId, String text, String type, String difficulty, String topic, int points) {
        this.id = id;
        this.quizId = quizId;
        this.text = text;
        this.type = type;
        this.difficulty = difficulty;
        this.topic = topic;
        this.points = points;
    }

    // JSON mapping helper methods
    public String getExtraDataJson() {
        Map<String, Object> extra = new HashMap<>();
        extra.put("options", options);
        extra.put("correctAnswers", correctAnswers);
        extra.put("matchingPairs", matchingPairs);
        extra.put("imagePath", imagePath);
        extra.put("codeSnippet", codeSnippet);
        return new Gson().toJson(extra);
    }

    public void setExtraDataFromJson(String json) {
        if (json == null || json.isEmpty()) return;
        try {
            Map<String, Object> extra = new Gson().fromJson(json, new TypeToken<Map<String, Object>>(){}.getType());
            if (extra.containsKey("options")) {
                this.options = (List<String>) extra.get("options");
            }
            if (extra.containsKey("correctAnswers")) {
                this.correctAnswers = (List<String>) extra.get("correctAnswers");
            }
            if (extra.containsKey("matchingPairs")) {
                this.matchingPairs = (Map<String, String>) extra.get("matchingPairs");
            }
            if (extra.containsKey("imagePath")) {
                this.imagePath = (String) extra.get("imagePath");
            }
            if (extra.containsKey("codeSnippet")) {
                this.codeSnippet = (String) extra.get("codeSnippet");
            }
        } catch (Exception e) {
            // Log fallback/error if serialization fails
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public List<String> getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(List<String> correctAnswers) { this.correctAnswers = correctAnswers; }

    public Map<String, String> getMatchingPairs() { return matchingPairs; }
    public void setMatchingPairs(Map<String, String> matchingPairs) { this.matchingPairs = matchingPairs; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getCodeSnippet() { return codeSnippet; }
    public void setCodeSnippet(String codeSnippet) { this.codeSnippet = codeSnippet; }
}
