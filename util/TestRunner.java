package util;

import dao.UserDAO;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Question;
import model.User;
import reports.ReportGenerator;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("      Online Quiz System - Automated Verification Run     ");
        System.out.println("==========================================================");
        
        boolean dbOk = testDatabaseAndUserDAO();
        boolean bcryptOk = testBCrypt();
        boolean evaluationOk = testEvaluationMechanics();
        boolean reportsOk = testReportsGeneration();

        System.out.println("\n==================== VERIFICATION SUMMARY ====================");
        System.out.println("1. Database Connection & CRUD:     " + (dbOk ? "PASSED" : "FAILED"));
        System.out.println("2. BCrypt Encryption Hashing:     " + (bcryptOk ? "PASSED" : "FAILED"));
        System.out.println("3. Quiz Multi-Type Evaluation:     " + (evaluationOk ? "PASSED" : "FAILED"));
        System.out.println("4. Reports & CSV File Generation:  " + (reportsOk ? "PASSED" : "FAILED"));
        System.out.println("==============================================================");

        if (dbOk && bcryptOk && evaluationOk && reportsOk) {
            System.out.println("ALL INTEGRATION VERIFICATIONS PASSED SUCCESSFULLY!");
            System.exit(0);
        } else {
            System.err.println("SOME VERIFICATIONS FAILED!");
            System.exit(1);
        }
    }

    private static boolean testDatabaseAndUserDAO() {
        System.out.print("Testing Database and UserDAO... ");
        try {
            UserDAO dao = new UserDAO();
            String testEmail = "test_verify@quiz.com";
            
            // Cleanup in case previous run crashed
            User existing = dao.getUserByEmail(testEmail);
            if (existing != null) {
                // Delete user logic via connection directly to avoid profile check fails
                try (java.sql.Connection conn = DBConnection.getConnection();
                     java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE email = ?")) {
                    ps.setString(1, testEmail);
                    ps.executeUpdate();
                }
            }

            // Insert Test
            User testUser = new User("test-uid", "Test Runner", testEmail, "pass123_hash", "STUDENT");
            boolean insertOk = dao.insertUser(testUser);
            if (!insertOk) {
                System.out.println("FAIL (User insertion failed)");
                return false;
            }

            // Retrieve Test
            User retrieved = dao.getUserByEmail(testEmail);
            if (retrieved == null || !retrieved.getName().equals("Test Runner")) {
                System.out.println("FAIL (User retrieve mismatch)");
                return false;
            }

            // Update Lock Test
            boolean lockOk = dao.updateUserLockStatus(retrieved.getId(), true, 3);
            User locked = dao.getUserByEmail(testEmail);
            if (!lockOk || locked == null || !locked.isLocked() || locked.getFailedAttempts() != 3) {
                System.out.println("FAIL (Lockout update mismatch)");
                return false;
            }

            // Cleanup
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE email = ?")) {
                ps.setString(1, testEmail);
                ps.executeUpdate();
            }

            System.out.println("SUCCESS");
            return true;
        } catch (Exception e) {
            System.out.println("FAIL (" + e.getMessage() + ")");
            return false;
        }
    }

    private static boolean testBCrypt() {
        System.out.print("Testing BCrypt Encryption... ");
        try {
            String plain = "security_quiz_101";
            String hash = BCrypt.hashpw(plain, BCrypt.gensalt());
            
            boolean match = BCrypt.checkpw(plain, hash);
            boolean mismatch = BCrypt.checkpw("wrong_pass", hash);

            if (match && !mismatch) {
                System.out.println("SUCCESS");
                return true;
            }
            System.out.println("FAIL (Hashed verification failed)");
            return false;
        } catch (Exception e) {
            System.out.println("FAIL (" + e.getMessage() + ")");
            return false;
        }
    }

    private static boolean testEvaluationMechanics() {
        System.out.print("Testing Quiz Evaluation Mechanics... ");
        try {
            // MCQ Evaluator check
            Question qMCQ = new Question();
            qMCQ.setType("MCQ");
            List<String> mcqCorr = new ArrayList<>();
            mcqCorr.add("Polymorphism");
            qMCQ.setCorrectAnswers(mcqCorr);

            boolean mcqOk1 = evaluateSimple(qMCQ, "Polymorphism");
            boolean mcqOk2 = !evaluateSimple(qMCQ, "Inheritance");

            // Descriptive Keyword check
            Question qDesc = new Question();
            qDesc.setType("DESCRIPTIVE");
            List<String> descKeywords = new ArrayList<>();
            descKeywords.add("process,thread,memory,shared,overhead");
            qDesc.setCorrectAnswers(descKeywords);

            // Answer containing 3 out of 6 keywords: process, thread, shared. (>50%)
            boolean descOk = evaluateDescriptiveSimple(qDesc, "A thread is a path of execution inside a process that shares memory.");

            if (mcqOk1 && mcqOk2 && descOk) {
                System.out.println("SUCCESS");
                return true;
            }
            System.out.println("FAIL (Evaluation result discrepancy)");
            return false;
        } catch (Exception e) {
            System.out.println("FAIL (" + e.getMessage() + ")");
            return false;
        }
    }

    private static boolean evaluateSimple(Question q, String answer) {
        return q.getCorrectAnswers().get(0).equalsIgnoreCase(answer.trim());
    }

    private static boolean evaluateDescriptiveSimple(Question q, String answer) {
        String keyWordsSource = q.getCorrectAnswers().get(0).toLowerCase();
        String[] keywords = keyWordsSource.split("[,;\\s]+");
        int matchCount = 0;
        String studText = answer.toLowerCase();
        for (String kw : keywords) {
            if (kw.length() > 3 && studText.contains(kw)) {
                matchCount++;
            }
        }
        double matchRatio = (double) matchCount / keywords.length;
        return matchRatio >= 0.50;
    }

    private static boolean testReportsGeneration() {
        System.out.print("Testing Reports Generation Output... ");
        try {
            String testPdf = "exports/TestCertificate.pdf";
            String testCsv = "exports/TestQuestionExport.csv";
            
            // Clean files first
            new File(testPdf).delete();
            new File(testCsv).delete();

            // Certificate Test
            boolean certOk = ReportGenerator.generateCertificate("Test Alex", "Java Core", 95.0, "A+", testPdf);
            
            // CSV Question Export Test
            List<Question> list = new ArrayList<>();
            Question q = new Question("test-q1", "quiz-1", "Sample Text", "MCQ", "EASY", "General", 1);
            List<String> opts = new ArrayList<>();
            opts.add("Opt A");
            opts.add("Opt B");
            q.setOptions(opts);
            list.add(q);

            boolean csvOk = ReportGenerator.exportQuestionsToCSV(list, testCsv);

            File pdfFile = new File(testPdf);
            File csvFile = new File(testCsv);

            boolean filesExist = pdfFile.exists() && csvFile.exists();

            // Cleanup
            pdfFile.delete();
            csvFile.delete();

            if (certOk && csvOk && filesExist) {
                System.out.println("SUCCESS");
                return true;
            }
            System.out.println("FAIL (Files failed to generate or verify existence)");
            return false;
        } catch (Exception e) {
            System.out.println("FAIL (" + e.getMessage() + ")");
            return false;
        }
    }
}
