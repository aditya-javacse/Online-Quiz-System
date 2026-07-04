package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import model.User;
import util.DBConnection;
import util.Logger;

public class UserDAO {

    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (id, name, email, password_hash, role, mfa_secret, is_locked, failed_attempts) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getMfaSecret());
            ps.setBoolean(7, user.isLocked());
            ps.setInt(8, user.getFailedAttempts());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error inserting user " + user.getEmail(), e);
            return false;
        }
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getString("id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setRole(rs.getString("role"));
                    u.setMfaSecret(rs.getString("mfa_secret"));
                    u.setLocked(rs.getBoolean("is_locked"));
                    u.setFailedAttempts(rs.getInt("failed_attempts"));
                    Timestamp ts = rs.getTimestamp("last_login");
                    if (ts != null) {
                        u.setLastLogin(ts.toLocalDateTime());
                    }
                    return u;
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching user by email " + email, e);
        }
        return null;
    }

    public boolean updateUserLockStatus(String id, boolean isLocked, int failedAttempts) {
        String sql = "UPDATE users SET is_locked = ?, failed_attempts = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isLocked);
            ps.setInt(2, failedAttempts);
            ps.setString(3, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating lock status for user " + id, e);
            return false;
        }
    }

    public boolean updateLastLogin(String id, LocalDateTime time) {
        String sql = "UPDATE users SET last_login = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(time));
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating last login for user " + id, e);
            return false;
        }
    }

    public boolean updateMfaSecret(String id, String secret) {
        String sql = "UPDATE users SET mfa_secret = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, secret);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating MFA secret for user " + id, e);
            return false;
        }
    }

    public boolean updatePassword(String email, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error updating password for email " + email, e);
            return false;
        }
    }

    public boolean logActivity(String email, String activity, String details) {
        String sql = "INSERT INTO logs (id, timestamp, user_email, activity, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(3, email);
            ps.setString(4, activity);
            ps.setString(5, details);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            Logger.error("Error writing activity log for " + email, e);
            return false;
        }
    }

    public int getLogCount() {
        String sql = "SELECT COUNT(*) FROM logs";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            Logger.error("Error getting log count", e);
        }
        return 0;
    }
}
