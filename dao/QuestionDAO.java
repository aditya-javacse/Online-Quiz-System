package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Question;
import util.DBConnection;
import util.Logger;

public class QuestionDAO {

    public boolean insertQuestion(Question q) {
        String sql = "INSERT INTO questions (id, quiz_id, text, type, difficulty, topic, points, extra_data) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getId());
            ps.setString(2, q.getQuizId());
            ps.setString(3, q.getText());
            ps.setString(4, q.getType());
            ps.setString(5, q.getDifficulty());
            ps.setString(6, q.getTopic());
            ps.setInt(7, q.getPoints());
            ps.setString(8, q.getExtraDataJson());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting question: " + q.getText(), e);
            return false;
        }
    }

    public boolean updateQuestion(Question q) {
        String sql = "UPDATE questions SET quiz_id = ?, text = ?, type = ?, difficulty = ?, topic = ?, points = ?, extra_data = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getQuizId());
            ps.setString(2, q.getText());
            ps.setString(3, q.getType());
            ps.setString(4, q.getDifficulty());
            ps.setString(5, q.getTopic());
            ps.setInt(6, q.getPoints());
            ps.setString(7, q.getExtraDataJson());
            ps.setString(8, q.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating question: " + q.getId(), e);
            return false;
        }
    }

    public boolean deleteQuestion(String id) {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error deleting question: " + id, e);
            return false;
        }
    }

    public Question getQuestionById(String id) {
        String sql = "SELECT * FROM questions WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToQuestion(rs);
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching question " + id, e);
        }
        return null;
    }

    public List<Question> getQuestionsByQuizId(String quizId) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE quiz_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToQuestion(rs));
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching questions for quiz " + quizId, e);
        }
        return list;
    }

    public List<Question> searchQuestions(String topic, String difficulty, String type) {
        List<Question> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM questions WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (topic != null && !topic.trim().isEmpty()) {
            sql.append(" AND LOWER(topic) = ?");
            params.add(topic.trim().toLowerCase());
        }
        if (difficulty != null && !difficulty.trim().isEmpty()) {
            sql.append(" AND difficulty = ?");
            params.add(difficulty.trim());
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append(" AND type = ?");
            params.add(type.trim());
        }

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToQuestion(rs));
                }
            }
        } catch (Exception e) {
            Logger.error("Error searching questions", e);
        }
        return list;
    }

    public List<Question> getAllQuestions() {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM questions";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToQuestion(rs));
            }
        } catch (Exception e) {
            Logger.error("Error fetching all questions", e);
        }
        return list;
    }

    private Question mapRowToQuestion(ResultSet rs) throws Exception {
        Question q = new Question();
        q.setId(rs.getString("id"));
        q.setQuizId(rs.getString("quiz_id"));
        q.setText(rs.getString("text"));
        q.setType(rs.getString("type"));
        q.setDifficulty(rs.getString("difficulty"));
        q.setTopic(rs.getString("topic"));
        q.setPoints(rs.getInt("points"));
        q.setExtraDataFromJson(rs.getString("extra_data"));
        return q;
    }
}
