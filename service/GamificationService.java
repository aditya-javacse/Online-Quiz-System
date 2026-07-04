package service;

import dao.StudentDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Badge;
import model.Student;
import util.DBConnection;
import util.Logger;

public class GamificationService {
    private static GamificationService instance;
    private final StudentDAO studentDAO = new StudentDAO();

    private GamificationService() {}

    public static synchronized GamificationService getInstance() {
        if (instance == null) {
            instance = new GamificationService();
        }
        return instance;
    }

    public synchronized void awardXPAndCheckBadges(String studentId, int xpGained, boolean isPerfect) {
        Student s = studentDAO.getStudentById(studentId);
        if (s == null) return;

        int oldXP = s.getXp();
        int newXP = oldXP + xpGained;
        s.setXp(newXP);

        // Calculate Streaks
        int currentStreak = s.getStreak();
        LocalDate today = LocalDate.now();
        LocalDate lastDate = s.getLastStreakDate();

        if (lastDate == null) {
            currentStreak = 1;
            s.setLastStreakDate(today);
        } else if (lastDate.isBefore(today)) {
            if (lastDate.equals(today.minusDays(1))) {
                currentStreak++;
            } else if (!lastDate.equals(today)) {
                currentStreak = 1; // reset streak if missed a day
            }
            s.setLastStreakDate(today);
        }
        s.setStreak(currentStreak);
        studentDAO.updateStudent(s);

        Logger.info("Awarded " + xpGained + " XP to student " + s.getName() + ". Total: " + newXP + ". Streak: " + currentStreak);

        // Check and award Badges
        checkAndAwardBadges(s, isPerfect);
    }

    private void checkAndAwardBadges(Student s, boolean isPerfect) {
        // Fetch existing badges
        List<String> existing = getBadgesByUserId(s.getId());

        if (!existing.contains("Quick Starter")) {
            insertBadge(s.getId(), "Quick Starter");
            Logger.info("Badge UNLOCKED for student " + s.getName() + ": Quick Starter");
        }

        if (isPerfect && !existing.contains("Perfect Scholar")) {
            insertBadge(s.getId(), "Perfect Scholar");
            Logger.info("Badge UNLOCKED for student " + s.getName() + ": Perfect Scholar");
        }

        if (s.getStreak() >= 3 && !existing.contains("Streak Master")) {
            insertBadge(s.getId(), "Streak Master");
            Logger.info("Badge UNLOCKED for student " + s.getName() + ": Streak Master");
        }

        if (s.getXp() >= 500 && !existing.contains("XP Gladiator")) {
            insertBadge(s.getId(), "XP Gladiator");
            Logger.info("Badge UNLOCKED for student " + s.getName() + ": XP Gladiator");
        }
    }

    private void insertBadge(String userId, String badgeName) {
        String sql = "INSERT INTO badges (id, user_id, badge_name, date_earned) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, userId);
            ps.setString(3, badgeName);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (Exception e) {
            Logger.error("Failed to insert badge " + badgeName + " for user " + userId, e);
        }
    }

    public List<String> getBadgesByUserId(String userId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT badge_name FROM badges WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("badge_name"));
                }
            }
        } catch (Exception e) {
            Logger.error("Error fetching badges for " + userId, e);
        }
        return list;
    }
}
