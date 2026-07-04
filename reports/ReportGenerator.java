package reports;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Question;
import model.QuizAttempt;
import util.Logger;

public class ReportGenerator {

    public static boolean generateCertificate(String studentName, String quizTitle, double score, String grade, String outputPath) {
        File dir = new File(outputPath).getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();

        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(outputPath));
            doc.open();

            // Setup Fonts
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 28, Font.BOLD, new BaseColor(41, 128, 185));
            Font subFont = new Font(Font.FontFamily.HELVETICA, 16, Font.ITALIC, BaseColor.GRAY);
            Font nameFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, BaseColor.BLACK);
            Font bodyFont = new Font(Font.FontFamily.HELVETICA, 14, Font.NORMAL, BaseColor.DARK_GRAY);
            Font metaFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, new BaseColor(46, 204, 113));

            Paragraph p1 = new Paragraph("CERTIFICATE OF EXCELLENCE", titleFont);
            p1.setAlignment(Element.ALIGN_CENTER);
            p1.setSpacingAfter(25);
            doc.add(p1);

            Paragraph p2 = new Paragraph("This is proudly presented to", subFont);
            p2.setAlignment(Element.ALIGN_CENTER);
            p2.setSpacingAfter(15);
            doc.add(p2);

            Paragraph p3 = new Paragraph(studentName, nameFont);
            p3.setAlignment(Element.ALIGN_CENTER);
            p3.setSpacingAfter(20);
            doc.add(p3);

            Paragraph p4 = new Paragraph("for outstanding performance and successfully passing the assessment:", bodyFont);
            p4.setAlignment(Element.ALIGN_CENTER);
            p4.setSpacingAfter(15);
            doc.add(p4);

            Paragraph p5 = new Paragraph("\"" + quizTitle + "\"", nameFont);
            p5.setAlignment(Element.ALIGN_CENTER);
            p5.setSpacingAfter(20);
            doc.add(p5);

            Paragraph p6 = new Paragraph("Scoring: " + String.format("%.1f", score) + "% | Grade: " + grade, metaFont);
            p6.setAlignment(Element.ALIGN_CENTER);
            p6.setSpacingAfter(40);
            doc.add(p6);

            Paragraph p7 = new Paragraph("Date Generated: " + java.time.LocalDate.now().toString(), subFont);
            p7.setAlignment(Element.ALIGN_CENTER);
            doc.add(p7);

            doc.close();
            Logger.info("Certificate PDF successfully generated: " + outputPath);
            return true;
        } catch (Exception e) {
            Logger.error("Failed to generate PDF Certificate at " + outputPath, e);
            return false;
        }
    }

    public static boolean generateQuizSummaryPDF(String quizTitle, List<QuizAttempt> attempts, String outputPath) {
        File dir = new File(outputPath).getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();

        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(outputPath));
            doc.open();

            Font headerFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(52, 73, 94));
            Font textFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);
            Font cellHeaderFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);

            Paragraph title = new Paragraph("Quiz Result Summary: " + quizTitle, headerFont);
            title.setSpacingAfter(20);
            doc.add(title);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);

            // Table Headers
            String[] headers = {"Student ID", "Score", "Percentage", "Result", "Cheats", "Date Attempted"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, cellHeaderFont));
                cell.setBackgroundColor(new BaseColor(52, 152, 219));
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (QuizAttempt qa : attempts) {
                table.addCell(new PdfPCell(new Paragraph(qa.getUserId(), textFont)));
                table.addCell(new PdfPCell(new Paragraph(String.valueOf(qa.getScore()), textFont)));
                table.addCell(new PdfPCell(new Paragraph(String.format("%.1f%%", qa.getPercentage()), textFont)));
                
                PdfPCell pfCell = new PdfPCell(new Paragraph(qa.getPassFail(), textFont));
                if ("PASS".equalsIgnoreCase(qa.getPassFail())) {
                    pfCell.setBackgroundColor(new BaseColor(223, 240, 216)); // Soft green
                } else {
                    pfCell.setBackgroundColor(new BaseColor(242, 222, 222)); // Soft red
                }
                table.addCell(pfCell);
                
                table.addCell(new PdfPCell(new Paragraph(String.valueOf(qa.getCheatingViolations()), textFont)));
                table.addCell(new PdfPCell(new Paragraph(qa.getDateAttempted().format(fmt), textFont)));
            }

            doc.add(table);
            doc.close();
            Logger.info("Summary report PDF generated: " + outputPath);
            return true;
        } catch (Exception e) {
            Logger.error("Failed to generate PDF Report: " + outputPath, e);
            return false;
        }
    }

    public static boolean exportQuestionsToCSV(List<Question> questions, String outputPath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            // Write CSV header
            writer.println("id,quiz_id,text,type,difficulty,topic,points,extra_data");
            for (Question q : questions) {
                writer.println(escapeCSV(q.getId()) + "," +
                               escapeCSV(q.getQuizId()) + "," +
                               escapeCSV(q.getText()) + "," +
                               escapeCSV(q.getType()) + "," +
                               escapeCSV(q.getDifficulty()) + "," +
                               escapeCSV(q.getTopic()) + "," +
                               q.getPoints() + "," +
                               escapeCSV(q.getExtraDataJson()));
            }
            Logger.info("Exported " + questions.size() + " questions to CSV: " + outputPath);
            return true;
        } catch (Exception e) {
            Logger.error("Failed to export questions to CSV", e);
            return false;
        }
    }

    public static List<Question> importQuestionsFromCSV(String inputPath) {
        List<Question> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) {
            String header = reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                // Quick split regex that respects quotes
                String[] tokens = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");
                if (tokens.length >= 7) {
                    Question q = new Question();
                    q.setId(unescapeCSV(tokens[0]).trim().isEmpty() ? UUID.randomUUID().toString() : unescapeCSV(tokens[0]));
                    q.setQuizId(unescapeCSV(tokens[1]));
                    q.setText(unescapeCSV(tokens[2]));
                    q.setType(unescapeCSV(tokens[3]));
                    q.setDifficulty(unescapeCSV(tokens[4]));
                    q.setTopic(unescapeCSV(tokens[5]));
                    q.setPoints(Integer.parseInt(unescapeCSV(tokens[6]).trim()));
                    if (tokens.length >= 8) {
                        q.setExtraDataFromJson(unescapeCSV(tokens[7]));
                    }
                    list.add(q);
                }
            }
            Logger.info("Successfully imported " + list.size() + " questions from CSV: " + inputPath);
        } catch (Exception e) {
            Logger.error("Failed to import questions from CSV: " + inputPath, e);
        }
        return list;
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String unescapeCSV(String value) {
        if (value == null) return "";
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
            return value.replace("\"\"", "\"");
        }
        return value;
    }
}
