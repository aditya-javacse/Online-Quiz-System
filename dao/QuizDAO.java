package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Quiz;
import util.DBConnection;
import util.Logger;

public class QuizDAO {

    public boolean insertQuiz(Quiz q) {
        String sql = "INSERT INTO quizzes (id, title, description, duration_minutes, passing_marks, negative_marking_weight, shuffle_questions, shuffle_options, attempts_allowed, start_time, end_time, is_published, practice_mode, competitive_mode) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getId());
            ps.setString(2, q.getTitle());
            ps.setString(3, q.getDescription());
            ps.setInt(4, q.getDurationMinutes());
            ps.setInt(5, q.getPassingMarks());
            ps.setDouble(6, q.getNegativeMarkingWeight());
            ps.setBoolean(7, q.isShuffleQuestions());
            ps.setBoolean(8, q.isShuffleOptions());
            ps.setInt(9, q.getAttemptsAllowed());
            ps.setTimestamp(10, q.getStartTime() != null ? Timestamp.valueOf(q.getStartTime()) : null);
            ps.setTimestamp(11, q.getEndTime() != null ? Timestamp.valueOf(q.getEndTime()) : null);
            ps.setBoolean(12, q.isPublished());
            ps.setBoolean(13, q.isPracticeMode());
            ps.setBoolean(14, q.isCompetitiveMode());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting quiz " + q.getTitle(), e);
            return false;
        }
    }

    public boolean updateQuiz(Quiz q) {
        String sql = "UPDATE quizzes SET title = ?, description = ?, duration_minutes = ?, passing_marks = ?, negative_marking_weight = ?, shuffle_questions = ?, shuffle_options = ?, attempts_allowed = ?, start_time = ?, end_time = ?, is_published = ?, practice_mode = ?, competitive_mode = ? " +
                     "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getTitle());
            ps.setString(2, q.getDescription());
            ps.setInt(3, q.getDurationMinutes());
            ps.setInt(4, q.getPassingMarks());
            ps.setDouble(5, q.getNegativeMarkingWeight());
            ps.setBoolean(6, q.isShuffleQuestions());
            ps.setBoolean(7, q.isShuffleOptions());
            ps.setInt(8, q.getAttemptsAllowed());
            ps.setTimestamp(9, q.getStartTime() != null ? Timestamp.valueOf(q.getStartTime()) : null);
            ps.setTimestamp(10, q.getEndTime() != null ? Timestamp.valueOf(q.getEndTime()) : null);
            ps.setBoolean(11, q.isPublished());
            ps.setBoolean(12, q.isPracticeMode());
            ps.setBoolean(13, q.isCompetitiveMode());
            ps.setString(14, q.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating quiz " + q.getId(), e);
            return false;
        }
    }

    public Quiz getQuizById(String id) {
        String sql = "SELECT * FROM quizzes WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToQuiz(rs);
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching quiz " + id, e);
        }
        return null;
    }

    public List<Quiz> getAllQuizzes() {
        List<Quiz> list = new ArrayList<>();
        String sql = "SELECT * FROM quizzes";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToQuiz(rs));
            }
        } catch (Exception e) {
            Logger.error("Error fetching all quizzes", e);
        }
        return list;
    }

    public List<Quiz> getPublishedQuizzes() {
        List<Quiz> list = new ArrayList<>();
        String sql = "SELECT * FROM quizzes WHERE is_published = TRUE";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToQuiz(rs));
            }
        } catch (Exception e) {
            Logger.error("Error fetching published quizzes", e);
        }
        return list;
    }

    public boolean deleteQuiz(String id) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error deleting quiz " + id, e);
            return false;
        }
    }

    private Quiz mapRowToQuiz(ResultSet rs) throws Exception {
        Quiz q = new Quiz();
        q.setId(rs.getString("id"));
        q.setTitle(rs.getString("title"));
        q.setDescription(rs.getString("description"));
        q.setDurationMinutes(rs.getInt("duration_minutes"));
        q.setPassingMarks(rs.getInt("passing_marks"));
        q.setNegativeMarkingWeight(rs.getDouble("negative_marking_weight"));
        q.setShuffleQuestions(rs.getBoolean("shuffle_questions"));
        q.setShuffleOptions(rs.getBoolean("shuffle_options"));
        q.setAttemptsAllowed(rs.getInt("attempts_allowed"));
        
        Timestamp start = rs.getTimestamp("start_time");
        if (start != null) {
            q.setStartTime(start.toLocalDateTime());
        }
        Timestamp end = rs.getTimestamp("end_time");
        if (end != null) {
            q.setEndTime(end.toLocalDateTime());
        }
        
        q.setPublished(rs.getBoolean("is_published"));
        q.setPracticeMode(rs.getBoolean("practice_mode"));
        q.setCompetitiveMode(rs.getBoolean("competitive_mode"));
        return q;
    }
}
