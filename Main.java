import dao.QuestionDAO;
import dao.QuizDAO;
import dao.StudentDAO;
import dao.UserDAO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;
import model.Question;
import model.Quiz;
import model.Student;
import model.User;
import service.AuthService;
import util.DBConnection;
import util.Logger;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        Logger.info("Launching Advanced Online Quiz System...");
        
        // Trigger DB Schema Verification
        try {
            DBConnection.getConnection().close();
        } catch (Exception e) {
            Logger.error("Critical: Database is not available on startup!", e);
        }

        // Initialize default seed accounts if database is empty
        seedDatabase();

        // Run GUI
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }

    private static void seedDatabase() {
        UserDAO userDAO = new UserDAO();
        QuizDAO quizDAO = new QuizDAO();
        QuestionDAO questionDAO = new QuestionDAO();

        // 1. Seed Users
        if (userDAO.getUserByEmail("admin@quiz.com") == null) {
            AuthService.getInstance().register("System Admin", "admin@quiz.com", "admin123", "ADMIN");
            Logger.info("Seeded Admin account: admin@quiz.com / admin123");
        }

        if (userDAO.getUserByEmail("instructor@quiz.com") == null) {
            AuthService.getInstance().register("Dr. Jane Doe", "instructor@quiz.com", "instructor123", "INSTRUCTOR");
            Logger.info("Seeded Instructor account: instructor@quiz.com / instructor123");
        }

        if (userDAO.getUserByEmail("student@quiz.com") == null) {
            AuthService.getInstance().register("Alex Smith", "student@quiz.com", "student123", "STUDENT");
            
            User alex = userDAO.getUserByEmail("student@quiz.com");
            Student s = new Student(alex.getId(), alex.getName(), alex.getEmail(), alex.getPasswordHash(),
                                    "ROLL-10123", "+1-555-0199", "Computer Science", "B.Tech CSE", 6, "");
            s.setXp(120);
            s.setStreak(2);
            s.setLastStreakDate(java.time.LocalDate.now().minusDays(1));
            new StudentDAO().insertStudent(s);

            Logger.info("Seeded Student account: student@quiz.com / student123");
        }

        // 2. Seed default Quiz and Questions
        String sampleQuizId = "java-bas";
        if (quizDAO.getQuizById(sampleQuizId) == null) {
            Quiz quiz = new Quiz();
            quiz.setId(sampleQuizId);
            quiz.setTitle("Java Programming Core Concepts");
            quiz.setDescription("Core programming assessment covering OOP, threading, syntax structures, and dynamic collections.");
            quiz.setDurationMinutes(10);
            quiz.setPassingMarks(3);
            quiz.setNegativeMarkingWeight(0.25);
            quiz.setShuffleQuestions(false);
            quiz.setShuffleOptions(false);
            quiz.setAttemptsAllowed(3);
            quiz.setStartTime(LocalDateTime.now());
            quiz.setEndTime(LocalDateTime.now().plusMonths(12));
            quiz.setPublished(true);
            quizDAO.insertQuiz(quiz);

            // Questions setup
            // Q1: MCQ
            Question q1 = new Question("q-001", sampleQuizId, "Which OOP concept allows a child class to provide a specific implementation of a method that is already defined by its superclass?", "MCQ", "EASY", "OOP Concepts", 1);
            List<String> q1Opts = new ArrayList<>();
            q1Opts.add("Method Overriding");
            q1Opts.add("Method Overloading");
            q1Opts.add("Encapsulation");
            q1Opts.add("Abstraction");
            q1.setOptions(q1Opts);
            List<String> q1Corr = new ArrayList<>();
            q1Corr.add("Method Overriding");
            q1.setCorrectAnswers(q1Corr);
            questionDAO.insertQuestion(q1);

            // Q2: True/False
            Question q2 = new Question("q-002", sampleQuizId, "In Java, interfaces can have body implementations inside default methods.", "TRUE_FALSE", "EASY", "Interfaces", 1);
            List<String> q2Opts = new ArrayList<>();
            q2Opts.add("True");
            q2Opts.add("False");
            q2.setOptions(q2Opts);
            List<String> q2Corr = new ArrayList<>();
            q2Corr.add("True");
            q2.setCorrectAnswers(q2Corr);
            questionDAO.insertQuestion(q2);

            // Q3: Fill in the Blanks
            Question q3 = new Question("q-003", sampleQuizId, "Which keyword is used to prevent a class from being inherited or a method from being overridden?", "FILL_IN_THE_BLANKS", "MEDIUM", "Modifiers", 1);
            List<String> q3Corr = new ArrayList<>();
            q3Corr.add("final");
            q3.setCorrectAnswers(q3Corr);
            questionDAO.insertQuestion(q3);

            // Q4: Multi-correct MCQ
            Question q4 = new Question("q-004", sampleQuizId, "Which of the following are valid interfaces in the Java Collections Framework?", "MULTIPLE_CORRECT", "MEDIUM", "Collections", 1);
            List<String> q4Opts = new ArrayList<>();
            q4Opts.add("List");
            q4Opts.add("Map");
            q4Opts.add("Dictionary");
            q4Opts.add("Set");
            q4.setOptions(q4Opts);
            List<String> q4Corr = new ArrayList<>();
            q4Corr.add("List");
            q4Corr.add("Map");
            q4Corr.add("Set");
            q4.setCorrectAnswers(q4Corr);
            questionDAO.insertQuestion(q4);

            // Q5: Code-based
            Question q5 = new Question("q-005", sampleQuizId, "Complete the Java code line to successfully instantiate a thread pool using the ExecutorService helper class.", "CODE", "HARD", "Multithreading", 1);
            q5.setCodeSnippet("import java.util.concurrent.Executors;\nimport java.util.concurrent.ExecutorService;\n\nExecutorService pool = ____________________________;");
            List<String> q5Corr = new ArrayList<>();
            q5Corr.add("Executors.newFixedThreadPool");
            q5.setCorrectAnswers(q5Corr);
            questionDAO.insertQuestion(q5);

            // Q6: Matching
            Question q6 = new Question("q-006", sampleQuizId, "Match the following Java memory segments to their specific storage behaviors:", "MATCHING", "HARD", "Memory Management", 1);
            Map<String, String> q6Pairs = new HashMap<>();
            q6Pairs.put("Heap Segment", "Objects allocation");
            q6Pairs.put("Stack Segment", "Method frame local variables");
            q6Pairs.put("Metaspace", "Class definitions structures");
            q6.setMatchingPairs(q6Pairs);
            questionDAO.insertQuestion(q6);

            // Q7: Descriptive
            Question q7 = new Question("q-007", sampleQuizId, "Briefly explain the primary difference between a process and a thread in modern operating systems.", "DESCRIPTIVE", "HARD", "Process Threads", 1);
            List<String> q7Corr = new ArrayList<>();
            q7Corr.add("process,thread,memory,shared,resource,overhead"); // keywords expected in descriptives evaluation
            q7.setCorrectAnswers(q7Corr);
            questionDAO.insertQuestion(q7);

            Logger.info("Seeded default quiz database: Java Core concepts");
        }
    }
}
