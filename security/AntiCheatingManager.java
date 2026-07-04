package security;

import dao.QuizAttemptDAO;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.util.UUID;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import model.Violation;
import util.Logger;

public class AntiCheatingManager {
    private static final int MAX_VIOLATIONS = 3;
    private int violationsCount = 0;
    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();
    private boolean active = false;

    public void startMonitoring(JFrame frame, String attemptId, Runnable onViolation, Runnable onAutoSubmit) {
        this.violationsCount = 0;
        this.active = true;

        // 1. Focus switches
        frame.addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                // Return to exam
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
                if (!active) return;
                triggerViolation(attemptId, "TAB_SWITCH / FOCUS_LOST", "Student left the exam window or switched tabs", frame, onViolation, onAutoSubmit);
            }
        });

        // 2. Disable Right Click globally on the frame contents
        frame.getContentPane().addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                checkPopup(e);
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                checkPopup(e);
            }
            private void checkPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    e.consume();
                }
            }
        });

        // 3. Disable copy/paste keys on RootPane
        String[] actions = {"copy", "paste", "cut"};
        int[] keys = {KeyEvent.VK_C, KeyEvent.VK_V, KeyEvent.VK_X};
        for (int i = 0; i < keys.length; i++) {
            KeyStroke ks = KeyStroke.getKeyStroke(keys[i], Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
            frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "none");
            frame.getRootPane().getActionMap().put("none", null);
        }

        // 4. Wipe clipboard on key presses inside the window
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() || e.isAltDown()) {
                    e.consume();
                    // Wipe clipboard to prevent copy-paste transfers
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(""), null);
                }
            }
        });
        frame.setFocusable(true);
        frame.requestFocus();
    }

    public void stopMonitoring() {
        this.active = false;
    }

    private void triggerViolation(String attemptId, String type, String details, JFrame frame, Runnable onViolation, Runnable onAutoSubmit) {
        if (!active) return;
        violationsCount++;

        Violation v = new Violation(UUID.randomUUID().toString(), attemptId, type, details);
        attemptDAO.insertViolation(v);
        Logger.warn("Exam violation recorded: " + type + " for attempt " + attemptId + ". Count: " + violationsCount);

        // Run UI violation update callback
        if (onViolation != null) {
            onViolation.run();
        }

        if (violationsCount >= MAX_VIOLATIONS) {
            active = false;
            JOptionPane.showMessageDialog(frame, 
                "Maximum cheating violations exceeded! Your quiz is being submitted automatically.", 
                "Security Breach!", 
                JOptionPane.ERROR_MESSAGE);
            if (onAutoSubmit != null) {
                onAutoSubmit.run();
            }
        } else {
            JOptionPane.showMessageDialog(frame, 
                "Violation Detected! You are not allowed to switch windows/tabs. \nWarning " + violationsCount + " of " + MAX_VIOLATIONS + ".", 
                "Cheating Warning!", 
                JOptionPane.WARNING_MESSAGE);
        }
    }

    public int getViolationsCount() {
        return violationsCount;
    }
}
