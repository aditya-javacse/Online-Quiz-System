package controller;

import dao.StudentDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.Instructor;
import model.Student;
import model.User;
import util.DBConnection;
import util.Logger;
import view.admin.AdminDashboard;
import view.instructor.InstructorDashboard;
import view.student.StudentDashboard;

public class MainController {

    public static void showDashboard(User user) {
        if (user == null) return;
        
        Logger.info("Transitioning user to dashboard. Role: " + user.getRole());

        switch (user.getRole().toUpperCase()) {
            case "ADMIN" -> {
                AdminDashboard admin = new AdminDashboard(user);
                admin.setVisible(true);
            }
            case "INSTRUCTOR" -> {
                Instructor instructor = getInstructorDetails(user);
                InstructorDashboard instDash = new InstructorDashboard(instructor);
                instDash.setVisible(true);
            }
            case "STUDENT" -> {
                Student student = new StudentDAO().getStudentById(user.getId());
                if (student == null) {
                    // Fallback in case profile record wasn't fully created
                    student = new Student(user.getId(), user.getName(), user.getEmail(), user.getPasswordHash(),
                                          "ROLL-DUMMY", "000-000", "CS", "Computer Science", 1, "");
                    new StudentDAO().insertStudent(student);
                }
                StudentDashboard studDash = new StudentDashboard(student);
                studDash.setVisible(true);
            }
        }
    }

    private static Instructor getInstructorDetails(User u) {
        Instructor inst = new Instructor(u.getId(), u.getName(), u.getEmail(), u.getPasswordHash(), "Computer Science", "PhD");
        
        String sql = "SELECT * FROM instructors WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    inst.setDepartment(rs.getString("department"));
                    inst.setQualification(rs.getString("qualification"));
                } else {
                    // Create default instructor details row
                    String insertSql = "INSERT INTO instructors (user_id, department, qualification) VALUES (?, ?, ?)";
                    try (PreparedStatement ps2 = conn.prepareStatement(insertSql)) {
                        ps2.setString(1, u.getId());
                        ps2.setString(2, inst.getDepartment());
                        ps2.setString(3, inst.getQualification());
                        ps2.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            Logger.error("Failed to fetch instructor details for user " + u.getId(), e);
        }
        return inst;
    }
}
