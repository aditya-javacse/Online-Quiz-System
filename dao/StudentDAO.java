package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Student;
import util.DBConnection;
import util.Logger;

public class StudentDAO {

    public boolean insertStudent(Student s) {
        String sql = "INSERT INTO students (user_id, roll_number, phone_number, department, course, semester, profile_picture, xp, streak, last_streak_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getRollNumber());
            ps.setString(3, s.getPhoneNumber());
            ps.setString(4, s.getDepartment());
            ps.setString(5, s.getCourse());
            ps.setInt(6, s.getSemester());
            ps.setString(7, s.getProfilePicture());
            ps.setInt(8, s.getXp());
            ps.setInt(9, s.getStreak());
            ps.setDate(10, s.getLastStreakDate() != null ? Date.valueOf(s.getLastStreakDate()) : null);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting student details for id " + s.getId(), e);
            return false;
        }
    }

    public boolean updateStudent(Student s) {
        String sqlUser = "UPDATE users SET name = ?, email = ? WHERE id = ?";
        String sqlStudent = "UPDATE students SET roll_number = ?, phone_number = ?, department = ?, course = ?, semester = ?, profile_picture = ?, xp = ?, streak = ?, last_streak_date = ? " +
                            "WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlUser);
                 PreparedStatement ps2 = conn.prepareStatement(sqlStudent)) {
                
                ps1.setString(1, s.getName());
                ps1.setString(2, s.getEmail());
                ps1.setString(3, s.getId());
                ps1.executeUpdate();

                ps2.setString(1, s.getRollNumber());
                ps2.setString(2, s.getPhoneNumber());
                ps2.setString(3, s.getDepartment());
                ps2.setString(4, s.getCourse());
                ps2.setInt(5, s.getSemester());
                ps2.setString(6, s.getProfilePicture());
                ps2.setInt(7, s.getXp());
                ps2.setInt(8, s.getStreak());
                ps2.setDate(9, s.getLastStreakDate() != null ? Date.valueOf(s.getLastStreakDate()) : null);
                ps2.setString(10, s.getId());
                ps2.executeUpdate();

                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                Logger.error("Failed transaction updating student " + s.getId(), ex);
                return false;
            }
        } catch (Exception e) {
            Logger.error("Connection error updating student " + s.getId(), e);
            return false;
        }
    }

    public Student getStudentById(String id) {
        String sql = "SELECT u.name, u.email, u.role, u.is_locked, u.failed_attempts, u.last_login, s.* " +
                     "FROM users u JOIN students s ON u.id = s.user_id WHERE u.id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
        } catch (Exception e) {
            Logger.error("Error retrieving student by id " + id, e);
        }
        return null;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT u.name, u.email, u.role, u.is_locked, u.failed_attempts, u.last_login, s.* " +
                     "FROM users u JOIN students s ON u.id = s.user_id ORDER BY s.xp DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToStudent(rs));
            }
        } catch (Exception e) {
            Logger.error("Error retrieving all students", e);
        }
        return list;
    }

    public List<Student> searchStudents(String query) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT u.name, u.email, u.role, u.is_locked, u.failed_attempts, u.last_login, s.* " +
                     "FROM users u JOIN students s ON u.id = s.user_id " +
                     "WHERE LOWER(u.name) LIKE ? OR LOWER(u.email) LIKE ? OR LOWER(s.roll_number) LIKE ? OR LOWER(s.department) LIKE ? " +
                     "ORDER BY s.xp DESC";
        String likeQuery = "%" + query.toLowerCase() + "%";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, likeQuery);
            ps.setString(2, likeQuery);
            ps.setString(3, likeQuery);
            ps.setString(4, likeQuery);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToStudent(rs));
                }
            }
        } catch (Exception e) {
            Logger.error("Error searching students with query: " + query, e);
        }
        return list;
    }

    public boolean deleteStudent(String id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error deleting student by id " + id, e);
            return false;
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws Exception {
        Student s = new Student();
        s.setId(rs.getString("user_id"));
        s.setName(rs.getString("name"));
        s.setEmail(rs.getString("email"));
        s.setRole(rs.getString("role"));
        s.setLocked(rs.getBoolean("is_locked"));
        s.setFailedAttempts(rs.getInt("failed_attempts"));
        
        Timestamp lastLoginTs = rs.getTimestamp("last_login");
        if (lastLoginTs != null) {
            s.setLastLogin(lastLoginTs.toLocalDateTime());
        }

        s.setRollNumber(rs.getString("roll_number"));
        s.setPhoneNumber(rs.getString("phone_number"));
        s.setDepartment(rs.getString("department"));
        s.setCourse(rs.getString("course"));
        s.setSemester(rs.getInt("semester"));
        s.setProfilePicture(rs.getString("profile_picture"));
        s.setXp(rs.getInt("xp"));
        s.setStreak(rs.getInt("streak"));
        
        Date lastStreakDate = rs.getDate("last_streak_date");
        if (lastStreakDate != null) {
            s.setLastStreakDate(lastStreakDate.toLocalDate());
        }
        
        return s;
    }
}
