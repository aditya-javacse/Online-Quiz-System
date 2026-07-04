package backup;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import util.DBConnection;
import util.Logger;

public class BackupManager {
    private static final String BACKUP_DIR = "backups";
    private static final String[] TABLES = {
        "users", "students", "instructors", "quizzes", 
        "questions", "quiz_attempts", "violations", "badges", "logs"
    };

    static {
        File dir = new File(BACKUP_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static String createBackup() {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String backupFilePath = BACKUP_DIR + "/backup_" + timestamp + ".sql";

        try (Connection conn = DBConnection.getConnection(); 
             Statement stmt = conn.createStatement();
             PrintWriter writer = new PrintWriter(new FileWriter(backupFilePath))) {

            writer.println("-- SQL Database Dump");
            writer.println("-- Generated on: " + new Date());
            writer.println("-- Mode: " + (DBConnection.isEmbedded() ? "H2" : "MySQL"));
            writer.println();

            // Disable constraints
            if (DBConnection.isEmbedded()) {
                writer.println("SET REFERENTIAL_INTEGRITY FALSE;");
            } else {
                writer.println("SET FOREIGN_KEY_CHECKS = 0;");
            }
            writer.println();

            for (String table : TABLES) {
                writer.println("-- Truncate and insert into: " + table);
                writer.println("DELETE FROM " + table + ";");

                try (ResultSet rs = stmt.executeQuery("SELECT * FROM " + table)) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int columns = meta.getColumnCount();

                    while (rs.next()) {
                        StringBuilder sql = new StringBuilder("INSERT INTO " + table + " (");
                        for (int i = 1; i <= columns; i++) {
                            sql.append(meta.getColumnName(i));
                            if (i < columns) sql.append(", ");
                        }
                        sql.append(") VALUES (");

                        for (int i = 1; i <= columns; i++) {
                            Object val = rs.getObject(i);
                            if (val == null) {
                                sql.append("NULL");
                            } else if (val instanceof Number || val instanceof Boolean) {
                                sql.append(val);
                            } else {
                                String escaped = val.toString().replace("'", "''");
                                sql.append("'").append(escaped).append("'");
                            }
                            if (i < columns) sql.append(", ");
                        }
                        sql.append(");");
                        writer.println(sql.toString());
                    }
                }
                writer.println();
            }

            // Re-enable constraints
            if (DBConnection.isEmbedded()) {
                writer.println("SET REFERENTIAL_INTEGRITY TRUE;");
            } else {
                writer.println("SET FOREIGN_KEY_CHECKS = 1;");
            }

            Logger.info("System backup created: " + backupFilePath);
            return backupFilePath;
        } catch (Exception e) {
            Logger.error("Failed to create database backup", e);
            return null;
        }
    }

    public static boolean restoreBackup(String backupFilePath) {
        File file = new File(backupFilePath);
        if (!file.exists()) {
            Logger.warn("Restore failed: Backup file does not exist: " + backupFilePath);
            return false;
        }

        try (Connection conn = DBConnection.getConnection(); 
             Statement stmt = conn.createStatement();
             BufferedReader reader = new BufferedReader(new FileReader(file))) {

            conn.setAutoCommit(false);
            try {
                String line;
                StringBuilder batch = new StringBuilder();

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--")) continue;

                    batch.append(line).append(" ");
                    if (line.endsWith(";")) {
                        String sql = batch.toString().trim();
                        // Strip trailing semi-colon for statement execution
                        sql = sql.substring(0, sql.length() - 1);
                        stmt.addBatch(sql);
                        batch.setLength(0);
                    }
                }

                stmt.executeBatch();
                conn.commit();
                Logger.info("Database successfully restored from " + backupFilePath);
                return true;
            } catch (Exception ex) {
                conn.rollback();
                Logger.error("Database transaction rolled back during restore operation", ex);
                return false;
            }
        } catch (Exception e) {
            Logger.error("Failed to restore database from backup " + backupFilePath, e);
            return false;
        }
    }
}
