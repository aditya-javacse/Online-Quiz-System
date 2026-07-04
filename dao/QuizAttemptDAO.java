package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.QuizAttempt;
import model.Violation;
import util.DBConnection;
import util.Logger;

public class QuizAttemptDAO {

    public boolean insertAttempt(QuizAttempt qa) {
        String sql = "INSERT INTO quiz_attempts (id, user_id, quiz_id, score, percentage, pass_fail, date_attempted, duration_seconds, correct_count, wrong_count, unattempted_count, negative_marks, cheating_violations, answers_json) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, qa.getId());
            ps.setString(2, qa.getUserId());
            ps.setString(3, qa.getQuizId());
            ps.setDouble(4, qa.getScore());
            ps.setDouble(5, qa.getPercentage());
            ps.setString(6, qa.getPassFail());
            ps.setTimestamp(7, Timestamp.valueOf(qa.getDateAttempted()));
            ps.setInt(8, qa.getDurationSeconds());
            ps.setInt(9, qa.getCorrectCount());
            ps.setInt(10, qa.getWrongCount());
            ps.setInt(11, qa.getUnattemptedCount());
            ps.setDouble(12, qa.getNegativeMarks());
            ps.setInt(13, qa.getCheatingViolations());
            ps.setString(14, qa.getAnswersJson());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting quiz attempt: " + qa.getId(), e);
            return false;
        }
    }

    public boolean updateAttemptAnswers(String attemptId, String answersJson) {
        String sql = "UPDATE quiz_attempts SET answers_json = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, answersJson);
            ps.setString(2, attemptId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error saving draft answers for attempt " + attemptId, e);
            return false;
        }
    }

    public boolean insertViolation(Violation v) {
        String sql = "INSERT INTO violations (id, attempt_id, timestamp, type, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getId());
            ps.setString(2, v.getAttemptId());
            ps.setTimestamp(3, Timestamp.valueOf(v.getTimestamp()));
            ps.setString(4, v.getType());
            ps.setString(5, v.getDetails());
            
            // Also increment the violation counter in the attempt
            String updateAttemptSql = "UPDATE quiz_attempts SET cheating_violations = cheating_violations + 1 WHERE id = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(updateAttemptSql)) {
                ps2.setString(1, v.getAttemptId());
                ps2.executeUpdate();
            }
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting violation", e);
            return false;
        }
    }

    public List<QuizAttempt> getAttemptsByUserId(String userId) {
        List<QuizAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM quiz_attempts WHERE user_id = ? ORDER BY date_attempted DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAttempt(rs));
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching attempts for user: " + userId, e);
        }
        return list;
    }

    public List<QuizAttempt> getAttemptsByQuizId(String quizId) {
        List<QuizAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM quiz_attempts WHERE quiz_id = ? ORDER BY score DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAttempt(rs));
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching attempts for quiz: " + quizId, e);
        }
        return list;
    }

    public List<Violation> getViolationsByAttemptId(String attemptId) {
        List<Violation> list = new ArrayList<>();
        String sql = "SELECT * FROM violations WHERE attempt_id = ? ORDER BY timestamp ASC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Violation v = new Violation();
                    v.setId(rs.getString("id"));
                    v.setAttemptId(rs.getString("attempt_id"));
                    v.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    v.setType(rs.getString("type"));
                    v.setDetails(rs.getString("details"));
                    list.add(v);
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching violations for attempt: " + attemptId, e);
        }
        return list;
    }

    public int getGlobalViolationCount() {
        String sql = "SELECT COUNT(*) FROM violations";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            Logger.error("Error getting global violation count", e);
        }
        return 0;
    }

    private QuizAttempt mapRowToAttempt(ResultSet rs) throws Exception {
        QuizAttempt qa = new QuizAttempt();
        qa.setId(rs.getString("id"));
        qa.setUserId(rs.getString("user_id"));
        qa.setQuizId(rs.getString("quiz_id"));
        qa.setScore(rs.getDouble("score"));
        qa.setPercentage(rs.getDouble("percentage"));
        qa.setPassFail(rs.getString("pass_fail"));
        qa.setDateAttempted(rs.getTimestamp("date_attempted").toLocalDateTime());
        qa.setDurationSeconds(rs.getInt("duration_seconds"));
        qa.setCorrectCount(rs.getInt("correct_count"));
        qa.setWrongCount(rs.getInt("wrong_count"));
        qa.setUnattemptedCount(rs.getInt("unattempted_count"));
        qa.setNegativeMarks(rs.getDouble("negative_marks"));
        qa.setCheatingViolations(rs.getInt("cheating_violations"));
        qa.setAnswersJson(rs.getString("answers_json"));
        return qa;
    }
}
