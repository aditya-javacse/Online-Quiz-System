package analytics;

import dao.QuizAttemptDAO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.QuizAttempt;

public class AnalyticsService {
    private static AnalyticsService instance;
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();

    private AnalyticsService() {}

    public static synchronized AnalyticsService getInstance() {
        if (instance == null) {
            instance = new AnalyticsService();
        }
        return instance;
    }

    public QuizStats getQuizStats(String quizId) {
        List<QuizAttempt> attempts = attemptDAO.getAttemptsByQuizId(quizId);
        QuizStats stats = new QuizStats();
        
        if (attempts.isEmpty()) {
            return stats; // empty stats
        }

        double totalScore = 0.0;
        double maxScore = Double.MIN_VALUE;
        double minScore = Double.MAX_VALUE;
        int passCount = 0;
        int failCount = 0;
        long totalDuration = 0;
        int totalViolations = 0;

        for (QuizAttempt qa : attempts) {
            double score = qa.getScore();
            totalScore += score;
            if (score > maxScore) maxScore = score;
            if (score < minScore) minScore = score;

            if ("PASS".equalsIgnoreCase(qa.getPassFail())) {
                passCount++;
            } else {
                failCount++;
            }

            totalDuration += qa.getDurationSeconds();
            totalViolations += qa.getCheatingViolations();
        }

        stats.attemptCount = attempts.size();
        stats.highestScore = maxScore;
        stats.lowestScore = minScore;
        stats.averageScore = totalScore / attempts.size();
        stats.passCount = passCount;
        stats.failCount = failCount;
        stats.passPercentage = ((double) passCount / attempts.size()) * 100.0;
        stats.failPercentage = ((double) failCount / attempts.size()) * 100.0;
        stats.avgDurationSeconds = (int) (totalDuration / attempts.size());
        stats.totalViolations = totalViolations;

        return stats;
    }

    public static class QuizStats {
        public int attemptCount = 0;
        public double highestScore = 0.0;
        public double lowestScore = 0.0;
        public double averageScore = 0.0;
        public int passCount = 0;
        public int failCount = 0;
        public double passPercentage = 0.0;
        public double failPercentage = 0.0;
        public int avgDurationSeconds = 0;
        public int totalViolations = 0;
    }
}
