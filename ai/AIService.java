package ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.Question;
import model.QuizAttempt;
import dao.QuizAttemptDAO;
import dao.QuestionDAO;

public class AIService {
    private static AIService instance;
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    private AIService() {}

    public static synchronized AIService getInstance() {
        if (instance == null) {
            instance = new AIService();
        }
        return instance;
    }

    /**
     * Topic extraction from notes/text using keyword frequency and capitalization heuristics.
     */
    public List<String> extractTopics(String text) {
        Set<String> topics = new HashSet<>();
        if (text == null || text.trim().isEmpty()) return new ArrayList<>();

        // Regex to find capitalized terms or tech words
        Pattern p = Pattern.compile("\\b(Java|OOP|SQL|Polymorphism|Inheritance|Database|Thread|Collection|MVC|REST|Exception)\\b", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        while (m.find()) {
            topics.add(m.group(1));
        }

        // Additional fallback topics
        if (topics.isEmpty()) {
            topics.add("General Knowledge");
        }
        return new ArrayList<>(topics);
    }

    /**
     * AI-based MCQ Generator. Generates multiple questions based on key sentence definitions.
     */
    public List<Question> generateMCQsFromText(String text, String quizId) {
        List<Question> list = new ArrayList<>();
        if (text == null || text.isEmpty()) return list;

        // Split text into sentences
        String[] sentences = text.split("[.?!]+");
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.length() < 15) continue;

            // Pattern: X is Y.
            if (sentence.toLowerCase().contains(" is ")) {
                int index = sentence.toLowerCase().indexOf(" is ");
                String subject = sentence.substring(0, index).trim();
                String predicate = sentence.substring(index + 4).trim();

                if (subject.length() > 2 && predicate.length() > 2) {
                    Question q = new Question();
                    q.setId(UUID.randomUUID().toString());
                    q.setQuizId(quizId);
                    q.setText("Complete the statement: '" + subject + " is ___________.'");
                    q.setType("MCQ");
                    q.setTopic(subject);
                    q.setPoints(1);
                    
                    // Predict difficulty
                    q.setDifficulty(predictDifficulty(q.getText()));

                    // Add options
                    List<String> opts = new ArrayList<>();
                    opts.add(predicate); // Correct Answer
                    
                    // Mock wrong options based on topic type
                    opts.add("a type of obsolete legacy architecture");
                    opts.add("unrelated to modern software engineering");
                    opts.add("a security threat in corporate networks");
                    
                    q.setOptions(opts);
                    List<String> corr = new ArrayList<>();
                    corr.add(predicate);
                    q.setCorrectAnswers(corr);

                    list.add(q);
                }
            }
        }
        return list;
    }

    public String predictDifficulty(String text) {
        if (text == null) return "EASY";
        String lower = text.toLowerCase();
        
        // Complexity heuristics
        boolean isCode = lower.contains("class ") || lower.contains("void ") || lower.contains("for(") || lower.contains("while(");
        boolean isHardWords = lower.contains("polymorphism") || lower.contains("multithreading") || lower.contains("synchronization") || lower.contains("asymmetric");

        if (isCode && isHardWords) return "HARD";
        if (isCode || isHardWords || text.length() > 80) return "MEDIUM";
        return "EASY";
    }

    /**
     * Duplicate question detector. Computes text similarity (Levenshtein ratio)
     */
    public boolean isDuplicate(Question newQ, List<Question> existingQs) {
        for (Question q : existingQs) {
            double sim = calculateSimilarity(newQ.getText(), q.getText());
            if (sim > 0.75) {
                return true;
            }
        }
        return false;
    }

    private double calculateSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        s1 = s1.replaceAll("\\s+", "").toLowerCase();
        s2 = s2.replaceAll("\\s+", "").toLowerCase();

        int len1 = s1.length();
        int len2 = s2.length();
        if (len1 == 0 && len2 == 0) return 1.0;
        if (len1 == 0 || len2 == 0) return 0.0;

        int[][] dp = new int[len1 + 1][len2 + 1];
        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }

        int max = Math.max(len1, len2);
        return 1.0 - ((double) dp[len1][len2] / max);
    }

    /**
     * Generate AI-powered study recommendations based on weak topics extracted from failures.
     */
    public List<String> getRecommendations(String userId) {
        List<String> recs = new ArrayList<>();
        List<QuizAttempt> attempts = attemptDAO.getAttemptsByUserId(userId);
        if (attempts.isEmpty()) {
            recs.add("No quiz attempts recorded yet. Attempt published quizzes to receive smart study recommendations!");
            return recs;
        }

        Map<String, TopicScore> stats = new HashMap<>();

        for (QuizAttempt attempt : attempts) {
            List<Question> questions = questionDAO.getQuestionsByQuizId(attempt.getQuizId());
            // Since we grade dynamically, we check wrong questions if answers exist
            Map<String, String> ansMap = new com.google.gson.Gson().fromJson(attempt.getAnswersJson(), 
                    new com.google.gson.reflect.TypeToken<Map<String, String>>(){}.getType());
            
            if (ansMap == null) continue;

            for (Question q : questions) {
                String top = q.getTopic();
                if (top == null || top.isEmpty()) top = "General Info";

                TopicScore ts = stats.computeIfAbsent(top, k -> new TopicScore());
                ts.total++;

                String studentAns = ansMap.get(q.getId());
                boolean isCorrect = evaluateAnswerSimple(q, studentAns);
                if (isCorrect) {
                    ts.correct++;
                }
            }
        }

        // Identify topics where student got less than 65% correct
        stats.forEach((topic, ts) -> {
            double pct = ts.total > 0 ? ((double) ts.correct / ts.total) * 100.0 : 0.0;
            if (pct < 65.0) {
                recs.add("Weak performance in topic: **" + topic + "** (Accuracy: " + String.format("%.1f", pct) + "%). Recommended Action: Review primary reference books and practice related mock questions.");
            }
        });

        if (recs.isEmpty()) {
            recs.add("Great job! Your topic score average is above 65%. Keep practicing to maintain excellence!");
        }

        return recs;
    }

    private boolean evaluateAnswerSimple(Question q, String studentAnswer) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) return false;
        List<String> correctList = q.getCorrectAnswers();
        if (correctList == null || correctList.isEmpty()) return false;
        return correctList.get(0).equalsIgnoreCase(studentAnswer.trim());
    }

    private static class TopicScore {
        int total = 0;
        int correct = 0;
    }
}
