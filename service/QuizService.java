package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dao.QuizAttemptDAO;
import dao.QuestionDAO;
import dao.QuizDAO;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import model.Question;
import model.Quiz;
import model.QuizAttempt;
import util.Logger;

public class QuizService {
    private static QuizService instance;
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();

    private QuizService() {}

    public static synchronized QuizService getInstance() {
        if (instance == null) {
            instance = new QuizService();
        }
        return instance;
    }

    public List<Question> startQuizSession(String quizId, boolean shuffle) {
        List<Question> questions = questionDAO.getQuestionsByQuizId(quizId);
        if (shuffle) {
            Collections.shuffle(questions);
        }
        return questions;
    }

    public QuizAttempt submitQuiz(String userId, String quizId, Map<String, String> rawAnswers, int durationSeconds, int cheatingViolations) {
        Quiz quiz = quizDAO.getQuizById(quizId);
        List<Question> questions = questionDAO.getQuestionsByQuizId(quizId);
        
        int correct = 0;
        int wrong = 0;
        int unattempted = 0;
        double score = 0.0;
        double negMarks = 0.0;

        for (Question q : questions) {
            String ans = rawAnswers.get(q.getId());
            if (ans == null || ans.trim().isEmpty()) {
                unattempted++;
                continue;
            }

            boolean isCorrect = evaluateAnswer(q, ans);
            if (isCorrect) {
                correct++;
                score += q.getPoints();
            } else {
                wrong++;
                if (quiz.getNegativeMarkingWeight() > 0.0) {
                    double penalty = q.getPoints() * quiz.getNegativeMarkingWeight();
                    negMarks += penalty;
                    score -= penalty;
                }
            }
        }

        double maxScore = questions.stream().mapToInt(Question::getPoints).sum();
        double pct = maxScore > 0 ? (score / maxScore) * 100.0 : 0.0;
        if (pct < 0) pct = 0;

        String passFail = score >= quiz.getPassingMarks() ? "PASS" : "FAIL";

        QuizAttempt attempt = new QuizAttempt();
        attempt.setId(UUID.randomUUID().toString());
        attempt.setUserId(userId);
        attempt.setQuizId(quizId);
        attempt.setScore(score);
        attempt.setPercentage(pct);
        attempt.setPassFail(passFail);
        attempt.setDurationSeconds(durationSeconds);
        attempt.setCorrectCount(correct);
        attempt.setWrongCount(wrong);
        attempt.setUnattemptedCount(unattempted);
        attempt.setNegativeMarks(negMarks);
        attempt.setCheatingViolations(cheatingViolations);
        attempt.setAnswersJson(new Gson().toJson(rawAnswers));

        attemptDAO.insertAttempt(attempt);

        // If student passed, award XP through Gamification
        if ("PASS".equals(passFail)) {
            int earnedXP = (int) (score * 10) + (pct >= 100.0 ? 50 : 0);
            GamificationService.getInstance().awardXPAndCheckBadges(userId, earnedXP, pct >= 100.0);
        }

        Logger.info("Quiz submitted for user " + userId + ". Result: " + passFail + " with Score: " + score);
        return attempt;
    }

    private boolean evaluateAnswer(Question q, String studentAnswer) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) return false;
        
        List<String> correctList = q.getCorrectAnswers();
        
        switch (q.getType()) {
            case "MCQ":
            case "TRUE_FALSE":
            case "IMAGE":
                if (correctList == null || correctList.isEmpty()) return false;
                return correctList.get(0).equalsIgnoreCase(studentAnswer.trim());

            case "MULTIPLE_CORRECT":
                try {
                    List<String> studentList = new Gson().fromJson(studentAnswer, new TypeToken<List<String>>(){}.getType());
                    if (studentList == null || correctList == null) return false;
                    if (studentList.size() != correctList.size()) return false;
                    for (String c : correctList) {
                        if (!studentList.contains(c)) return false;
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                }

            case "FILL_IN_THE_BLANKS":
                if (correctList == null || correctList.isEmpty()) return false;
                return correctList.get(0).trim().equalsIgnoreCase(studentAnswer.trim());

            case "MATCHING":
                try {
                    Map<String, String> studentMap = new Gson().fromJson(studentAnswer, new TypeToken<Map<String, String>>(){}.getType());
                    Map<String, String> correctMap = q.getMatchingPairs();
                    if (studentMap == null || correctMap == null) return false;
                    if (studentMap.size() != correctMap.size()) return false;
                    for (Map.Entry<String, String> entry : correctMap.entrySet()) {
                        if (!entry.getValue().equalsIgnoreCase(studentMap.get(entry.getKey()))) return false;
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                }

            case "DESCRIPTIVE":
                // AI/Smart Heuristic: Contains at least 60% of the keywords
                if (correctList == null || correctList.isEmpty()) return false;
                String keyWordsSource = correctList.get(0).toLowerCase();
                String[] keywords = keyWordsSource.split("[,;\\s]+");
                int matchCount = 0;
                String studText = studentAnswer.toLowerCase();
                for (String kw : keywords) {
                    if (kw.length() > 3 && studText.contains(kw)) {
                        matchCount++;
                    }
                }
                double matchRatio = keywords.length > 0 ? (double) matchCount / keywords.length : 0.0;
                return matchRatio >= 0.50; // Pass mark for descriptive contains 50% keyword match

            case "CODE":
                // Check if key code constructs match
                if (correctList == null || correctList.isEmpty()) return false;
                String codeSample = studentAnswer.replaceAll("\\s+", "");
                for (String requiredKey : correctList) {
                    if (!codeSample.contains(requiredKey.replaceAll("\\s+", ""))) return false;
                }
                return true;
        }
        return false;
    }

    public static String calculateGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }
}
