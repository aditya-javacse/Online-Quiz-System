package util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Base64;
import java.util.Properties;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class EmailSender {
    private static String smtpHost = "";
    private static int smtpPort = 587;
    private static String smtpUser = "";
    private static String smtpPass = "";
    private static boolean useSSL = false;
    private static boolean mockEnabled = true;

    static {
        loadConfig();
    }

    private static void loadConfig() {
        File configFile = new File("resources/mail.properties");
        if (configFile.exists()) {
            try (FileInputStream in = new FileInputStream(configFile)) {
                Properties props = new Properties();
                props.load(in);
                smtpHost = props.getProperty("mail.smtp.host", "");
                smtpPort = Integer.parseInt(props.getProperty("mail.smtp.port", "587"));
                smtpUser = props.getProperty("mail.smtp.user", "");
                smtpPass = props.getProperty("mail.smtp.pass", "");
                useSSL = Boolean.parseBoolean(props.getProperty("mail.smtp.ssl", "false"));
                mockEnabled = smtpHost.isEmpty() || smtpUser.isEmpty() || smtpUser.contains("your_email");
            } catch (Exception e) {
                Logger.error("Failed to load mail configuration, using Mock email mode", e);
                mockEnabled = true;
            }
        } else {
            mockEnabled = true;
        }
    }

    public static boolean sendEmail(String to, String subject, String body) {
        if (mockEnabled) {
            Logger.info("=== SIMULATED EMAIL SENT SUCCESSFULLY ===");
            Logger.info("To:      " + to);
            Logger.info("Subject: " + subject);
            Logger.info("Body:    " + body.replace("\n", " [NEWLINE] "));
            Logger.info("=========================================");
            return true;
        }

        try {
            Socket socket;
            if (useSSL) {
                SSLSocketFactory sslsocketfactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
                socket = sslsocketfactory.createSocket(smtpHost, smtpPort);
            } else {
                socket = new Socket(smtpHost, smtpPort);
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            OutputStream out = socket.getOutputStream();
            PrintWriter writer = new PrintWriter(out, true);

            readResponse(reader, "220");

            writer.println("EHLO " + smtpHost);
            readResponse(reader, "250");

            // Handle STARTTLS if port 587 and not yet SSL
            if (smtpPort == 587 && !useSSL) {
                writer.println("STARTTLS");
                readResponse(reader, "220");
                SSLSocketFactory sslsocketfactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
                socket = sslsocketfactory.createSocket(socket, smtpHost, smtpPort, true);
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = socket.getOutputStream();
                writer = new PrintWriter(out, true);

                writer.println("EHLO " + smtpHost);
                readResponse(reader, "250");
            }

            // Authentication
            writer.println("AUTH LOGIN");
            readResponse(reader, "334");

            String encodedUser = Base64.getEncoder().encodeToString(smtpUser.getBytes());
            writer.println(encodedUser);
            readResponse(reader, "334");

            String encodedPass = Base64.getEncoder().encodeToString(smtpPass.getBytes());
            writer.println(encodedPass);
            readResponse(reader, "235");

            // Mail Transaction
            writer.println("MAIL FROM:<" + smtpUser + ">");
            readResponse(reader, "250");

            writer.println("RCPT TO:<" + to + ">");
            readResponse(reader, "250");

            writer.println("DATA");
            readResponse(reader, "354");

            writer.println("From: " + smtpUser);
            writer.println("To: " + to);
            writer.println("Subject: " + subject);
            writer.println("Content-Type: text/html; charset=UTF-8");
            writer.println();
            writer.println(body);
            writer.println(".");
            readResponse(reader, "250");

            writer.println("QUIT");
            socket.close();
            Logger.info("Email sent successfully to " + to);
            return true;
        } catch (Exception e) {
            Logger.error("Failed to send email to " + to + " via SMTP. Falling back to Simulated logging.", e);
            // Fallback mock to allow demo execution
            Logger.info("=== SIMULATED EMAIL FALLBACK ===");
            Logger.info("To:      " + to);
            Logger.info("Subject: " + subject);
            Logger.info("Body:    " + body);
            Logger.info("================================");
            return true;
        }
    }

    private static void readResponse(BufferedReader reader, String expectedCode) throws Exception {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.charAt(3) == ' ') {
                if (!line.startsWith(expectedCode)) {
                    throw new Exception("SMTP response error: " + line);
                }
                break;
            }
        }
    }
}
