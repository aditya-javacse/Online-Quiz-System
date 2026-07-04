package util;

import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;

public class DBConnection {
    private static String dbUrl = "";
    private static String dbUser = "";
    private static String dbPass = "";
    private static String dbDriver = "";
    private static boolean isH2 = false;

    static {
        loadConfig();
        initializeDatabase();
    }

    private static void loadConfig() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        File configFile = new File("resources/database.properties");
        Properties props = new Properties();
        
        if (configFile.exists()) {
            try (FileInputStream in = new FileInputStream(configFile)) {
                props.load(in);
                dbDriver = props.getProperty("db.driver", "org.h2.Driver");
                dbUrl = props.getProperty("db.url", "jdbc:h2:./data/quizdb;MODE=MySQL;DB_CLOSE_DELAY=-1");
                dbUser = props.getProperty("db.user", "sa");
                dbPass = props.getProperty("db.pass", "");
            } catch (Exception e) {
                Logger.error("Failed to read database.properties, falling back to embedded H2", e);
                setH2Defaults();
            }
        } else {
            setH2Defaults();
        }
        
        isH2 = dbUrl.contains("jdbc:h2:");
    }

    private static void setH2Defaults() {
        dbDriver = "org.h2.Driver";
        dbUrl = "jdbc:h2:./data/quizdb;MODE=MySQL;DB_CLOSE_DELAY=-1";
        dbUser = "sa";
        dbPass = "";
    }

    public static Connection getConnection() throws Exception {
        try {
            Class.forName(dbDriver);
            return DriverManager.getConnection(dbUrl, dbUser, dbPass);
        } catch (Exception e) {
            if (!isH2) {
                Logger.warn("Failed to connect to MySQL database at " + dbUrl + ". Falling back to local embedded H2.");
                setH2Defaults();
                isH2 = true;
                Class.forName(dbDriver);
                return DriverManager.getConnection(dbUrl, dbUser, dbPass);
            }
            throw e;
        }
    }

    public static boolean isEmbedded() {
        return isH2;
    }

    private static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            Logger.info("Database connection established. Active engine: " + (isH2 ? "H2 (Embedded)" : "MySQL (External)"));
            
            // 1. Users Table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "name VARCHAR(100) NOT NULL, " +
                         "email VARCHAR(100) UNIQUE NOT NULL, " +
                         "password_hash VARCHAR(100) NOT NULL, " +
                         "role VARCHAR(20) NOT NULL, " +
                         "mfa_secret VARCHAR(50), " +
                         "is_locked BOOLEAN DEFAULT FALSE, " +
                         "failed_attempts INT DEFAULT 0, " +
                         "last_login TIMESTAMP)");

            // 2. Students Table
            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                         "user_id VARCHAR(50) PRIMARY KEY, " +
                         "roll_number VARCHAR(50), " +
                         "phone_number VARCHAR(20), " +
                         "department VARCHAR(100), " +
                         "course VARCHAR(100), " +
                         "semester INT, " +
                         "profile_picture VARCHAR(255), " +
                         "xp INT DEFAULT 0, " +
                         "streak INT DEFAULT 0, " +
                         "last_streak_date DATE, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

            // 3. Instructors Table
            stmt.execute("CREATE TABLE IF NOT EXISTS instructors (" +
                         "user_id VARCHAR(50) PRIMARY KEY, " +
                         "department VARCHAR(100), " +
                         "qualification VARCHAR(100), " +
                         "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

            // 4. Quizzes Table
            stmt.execute("CREATE TABLE IF NOT EXISTS quizzes (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "title VARCHAR(150) NOT NULL, " +
                         "description TEXT, " +
                         "duration_minutes INT NOT NULL, " +
                         "passing_marks INT NOT NULL, " +
                         "negative_marking_weight DOUBLE DEFAULT 0.0, " +
                         "shuffle_questions BOOLEAN DEFAULT FALSE, " +
                         "shuffle_options BOOLEAN DEFAULT FALSE, " +
                         "attempts_allowed INT DEFAULT 1, " +
                         "start_time TIMESTAMP, " +
                         "end_time TIMESTAMP, " +
                         "is_published BOOLEAN DEFAULT FALSE, " +
                         "practice_mode BOOLEAN DEFAULT FALSE, " +
                         "competitive_mode BOOLEAN DEFAULT FALSE)");

            // 5. Questions Table
            stmt.execute("CREATE TABLE IF NOT EXISTS questions (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "quiz_id VARCHAR(50), " +
                         "text TEXT NOT NULL, " +
                         "type VARCHAR(30) NOT NULL, " +
                         "difficulty VARCHAR(20) NOT NULL, " +
                         "topic VARCHAR(50), " +
                         "points INT DEFAULT 1, " +
                         "extra_data TEXT, " + // Stores options, matches, correct answers as JSON
                         "FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");

            // 6. Quiz Attempts Table
            stmt.execute("CREATE TABLE IF NOT EXISTS quiz_attempts (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "user_id VARCHAR(50), " +
                         "quiz_id VARCHAR(50), " +
                         "score DOUBLE, " +
                         "percentage DOUBLE, " +
                         "pass_fail VARCHAR(10), " +
                         "date_attempted TIMESTAMP, " +
                         "duration_seconds INT, " +
                         "correct_count INT, " +
                         "wrong_count INT, " +
                         "unattempted_count INT, " +
                         "negative_marks DOUBLE, " +
                         "cheating_violations INT, " +
                         "answers_json TEXT, " + // Stores attempt detailed answers as JSON
                         "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, " +
                         "FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");

            // 7. Violations Table
            stmt.execute("CREATE TABLE IF NOT EXISTS violations (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "attempt_id VARCHAR(50), " +
                         "timestamp TIMESTAMP, " +
                         "type VARCHAR(50), " +
                         "details VARCHAR(255), " +
                         "FOREIGN KEY (attempt_id) REFERENCES quiz_attempts(id) ON DELETE CASCADE)");

            // 8. Badges Table
            stmt.execute("CREATE TABLE IF NOT EXISTS badges (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "user_id VARCHAR(50), " +
                         "badge_name VARCHAR(100), " +
                         "date_earned TIMESTAMP, " +
                         "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

            // 9. Activity Logs Table
            stmt.execute("CREATE TABLE IF NOT EXISTS logs (" +
                         "id VARCHAR(50) PRIMARY KEY, " +
                         "timestamp TIMESTAMP, " +
                         "user_email VARCHAR(100), " +
                         "activity VARCHAR(150), " +
                         "details TEXT)");

            Logger.info("Database schema checked and verified successfully.");
        } catch (Exception e) {
            Logger.error("Failed to initialize database schema", e);
        }
    }
}
