package service;

import dao.UserDAO;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import model.User;
import util.BCrypt;
import util.EmailSender;
import util.Logger;

public class AuthService {
    private static AuthService instance;
    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    // Temporary storage for OTPs (email -> OTPDetails)
    private final Map<String, OTPDetails> otpMap = new HashMap<>();

    private AuthService() {}

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        if (currentUser != null) {
            userDAO.logActivity(currentUser.getEmail(), "LOGOUT", "User logged out successfully");
            currentUser = null;
        }
    }

    public boolean register(String name, String email, String password, String role) {
        if (userDAO.getUserByEmail(email) != null) {
            Logger.warn("Registration failed. Email already registered: " + email);
            return false;
        }

        String id = java.util.UUID.randomUUID().toString();
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        User u = new User(id, name, email, hash, role);
        
        boolean ok = userDAO.insertUser(u);
        if (ok) {
            userDAO.logActivity(email, "REGISTER", "Account created with role " + role);
        }
        return ok;
    }

    public LoginResult login(String email, String password) {
        User u = userDAO.getUserByEmail(email);
        if (u == null) {
            return new LoginResult(false, "Invalid email or password", null);
        }

        if (u.isLocked()) {
            userDAO.logActivity(email, "LOGIN_FAILED", "Blocked login attempt on LOCKED account");
            return new LoginResult(false, "Account is locked due to too many failed attempts. Reset password to unlock.", null);
        }

        if (BCrypt.checkpw(password, u.getPasswordHash())) {
            // Success
            userDAO.updateLastLogin(u.getId(), LocalDateTime.now());
            userDAO.updateUserLockStatus(u.getId(), false, 0); // Reset failures
            currentUser = u;
            userDAO.logActivity(email, "LOGIN_SUCCESS", "Logged in using role " + u.getRole());
            
            if (u.getMfaSecret() != null && !u.getMfaSecret().isEmpty()) {
                return new LoginResult(true, "MFA_REQUIRED", u);
            }
            return new LoginResult(true, "SUCCESS", u);
        } else {
            // Failure
            int failed = u.getFailedAttempts() + 1;
            boolean lock = false;
            String msg = "Invalid email or password";
            if (failed >= 3) {
                lock = true;
                msg = "Account has been locked after 3 failed attempts.";
                Logger.warn("Locking user account: " + email + " due to 3 consecutive failures.");
            }
            userDAO.updateUserLockStatus(u.getId(), lock, failed);
            userDAO.logActivity(email, "LOGIN_FAILED", "Failed attempt #" + failed + (lock ? " - ACCOUNT LOCKED" : ""));
            return new LoginResult(false, msg, null);
        }
    }

    public boolean sendPasswordResetOTP(String email) {
        User u = userDAO.getUserByEmail(email);
        if (u == null) return false;

        String otp = String.format("%06d", new Random().nextInt(1000000));
        otpMap.put(email, new OTPDetails(otp, LocalDateTime.now().plusMinutes(5)));

        String emailBody = "<h3>Online Quiz System - Password Reset Request</h3>" +
                           "<p>Your one-time authorization code is: <b>" + otp + "</b></p>" +
                           "<p>This code will expire in 5 minutes. If you did not request this, please secure your account.</p>";
        
        EmailSender.sendEmail(email, "Your Password Reset OTP Code", emailBody);
        userDAO.logActivity(email, "OTP_REQUEST", "Requested password reset code");
        return true;
    }

    public boolean resetPasswordWithOTP(String email, String otp, String newPassword) {
        OTPDetails details = otpMap.get(email);
        if (details == null || details.isExpired() || !details.otp.equals(otp)) {
            userDAO.logActivity(email, "PASSWORD_RESET_FAILED", "Failed OTP verification code");
            return false;
        }

        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        boolean ok = userDAO.updatePassword(email, newHash);
        if (ok) {
            // Unlock account if it was locked
            User u = userDAO.getUserByEmail(email);
            if (u != null) {
                userDAO.updateUserLockStatus(u.getId(), false, 0);
            }
            otpMap.remove(email);
            userDAO.logActivity(email, "PASSWORD_RESET_SUCCESS", "Reset password and unlocked account");
        }
        return ok;
    }

    public static class LoginResult {
        public final boolean success;
        public final String status; // SUCCESS, MFA_REQUIRED, or error message
        public final User user;

        public LoginResult(boolean success, String status, User user) {
            this.success = success;
            this.status = status;
            this.user = user;
        }
    }

    private static class OTPDetails {
        final String otp;
        final LocalDateTime expiry;

        OTPDetails(String otp, LocalDateTime expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }

        boolean isExpired() {
            return LocalDateTime.now().isAfter(expiry);
        }
    }
}
