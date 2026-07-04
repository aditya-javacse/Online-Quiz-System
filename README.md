# 🎓 Advanced Online Quiz System

<div align="center">

![Java](https://img.shields.io/badge/Java-SE%2026+-orange?style=for-the-badge&logo=java)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-blue?style=for-the-badge)
![H2](https://img.shields.io/badge/Database-H2-green?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-Supported-4479A1?style=for-the-badge&logo=mysql)
![License](https://img.shields.io/badge/License-MIT-success?style=for-the-badge)

### A Modern Desktop-Based Quiz Management System built with Java Swing

An enterprise-level quiz platform featuring **Role-Based Authentication**, **Gamification**, **Anti-Cheating Security**, **Analytics Dashboard**, **PDF Reports**, and **Database Backup & Recovery**.

</div>

---

# ✨ Features

## 👤 Multi-Role Authentication

The application provides separate dashboards for different user roles.

### 🛠️ System Administrator

- User Management
- Instructor & Student Management
- Monitor System Logs
- Configure Database Settings
- Trigger Database Backup
- Manage Platform Settings

---

### 👨‍🏫 Instructor Portal

- Create & Publish Quizzes
- Build Question Banks
- Multiple Question Types
  - Multiple Choice (MCQ)
  - True/False
  - Fill in the Blanks
- View Student Results
- Quiz Analytics Dashboard
- Export Reports as PDF

---

### 👨‍🎓 Student Portal

- Take Timed Quizzes
- View Quiz History
- Earn XP
- Daily Login Streaks
- Achievement Badges
- Track Performance Statistics
- Download Certificates

---

# 🛡️ Advanced Anti-Cheating System

The system includes an advanced **AntiCheatingManager** to maintain examination integrity.

### ✅ Focus Monitoring

- Detects when students switch tabs or lose window focus.
- Every violation increases the violation counter.

### ✅ Clipboard Protection

Blocks

- Ctrl + C
- Ctrl + X
- Ctrl + V

Also clears clipboard contents automatically.

### ✅ Right Click Blocking

Disables context menu interactions during quizzes.

### ✅ Automatic Submission

If a student exceeds **3 security violations**, the quiz is automatically submitted.

---

# 🏆 Gamification System

The built-in **GamificationService** keeps students motivated.

## ⭐ XP System

Students earn XP based on

- Quiz Score
- Correct Answers
- Completed Quizzes

---

## 🔥 Daily Streaks

Rewards consistent daily participation.

---

## 🏅 Achievement Badges

| Badge | Requirement |
|--------|-------------|
| 🚀 Quick Starter | Complete your first quiz |
| 🎯 Perfect Scholar | Score 100% on any quiz |
| 🔥 Streak Master | Maintain a 3-day streak |
| ⚔️ XP Gladiator | Reach 500 XP |

---

# 📊 Analytics Dashboard

Provides detailed quiz statistics including

- Highest Score
- Lowest Score
- Average Score
- Pass Percentage
- Fail Percentage
- Average Completion Time
- Student Performance Reports

---

# 📄 PDF Export

Generate professional PDF documents including

- Student Certificates
- Quiz Reports
- Instructor Analytics
- Result Summaries

Powered by **iTextPDF**.

---

# 💾 Backup & Recovery

The integrated **BackupManager** allows administrators to

- Export complete database
- Backup SQL schema
- Recover application data
- Protect against data loss

---

# 🛠 Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java SE 26+ |
| UI | Java Swing |
| Look & Feel | FlatLaf 3.4.1 |
| Database | Embedded H2 / MySQL |
| JSON | Gson |
| PDF | iTextPDF |
| JDBC | MySQL Connector/J |

---

# 📁 Project Structure

```text
Online-Quiz-System/
│
├── ai/                  # AI integrations
├── analytics/           # Quiz analytics
├── backup/              # Database backup
├── bin/                 # Compiled classes
├── controller/          # Controllers
├── dao/                 # Data Access Layer
├── data/                # Embedded H2 Database
├── exports/             # PDF exports
├── lib/                 # External libraries
├── logs/                # Log files
├── model/               # Models
├── resources/           # Configuration files
├── security/            # Anti-cheating
├── service/             # Business services
├── util/                # Utilities
└── view/                # Swing GUI
```

---

# 🚀 Installation

## 1️⃣ Clone Repository

```bash
git clone https://github.com/yourusername/Online-Quiz-System.git
cd Online-Quiz-System
```

---

## 2️⃣ Download Required Libraries

Run

```powershell
./download_libs.ps1
```

---

## 3️⃣ Configure Database

Edit

```
resources/database.properties
```

Choose

- Embedded H2
- MySQL

---

## 4️⃣ Configure Email (Optional)

Edit

```
resources/mail.properties
```

Configure SMTP settings for

- OTP Verification
- Password Recovery
- Notifications

---

## 5️⃣ Run Application

### PowerShell

```powershell
./run.ps1
```

### Command Prompt

```cmd
run.bat
```

---

# 🔑 Default Login Accounts

| Role | Email | Password |
|------|-------|----------|
| 👑 Admin | admin@quiz.com | admin123 |
| 👨‍🏫 Instructor | instructor@quiz.com | instructor123 |
| 👨‍🎓 Student | student@quiz.com | student123 |

> These accounts are automatically seeded when the database is empty.

---

# 📸 Screenshots

## Login Screen

```
screenshots/login.png
```

<img src="screenshots/login.png" width="850"/>

---

## Admin Dashboard

<img src="screenshots/admin-dashboard.png" width="850"/>

---

## Instructor Dashboard

<img src="screenshots/instructor-dashboard.png" width="850"/>

---

## Student Dashboard

<img src="screenshots/student-dashboard.png" width="850"/>

---

## Quiz Window

<img src="screenshots/quiz-window.png" width="850"/>

---

## Analytics Dashboard

<img src="screenshots/analytics.png" width="850"/>

---

## Achievement Badges

<img src="screenshots/badges.png" width="850"/>

---

## Quiz Result

<img src="screenshots/result.png" width="850"/>

---

## PDF Certificate

<img src="screenshots/certificate.png" width="850"/>

---

# 🌟 Future Improvements

- AI Generated Questions
- AI Difficulty Prediction
- Online Multiplayer Quiz
- Leaderboards
- Dark Mode
- Cloud Database Support
- Email Notifications
- Question Import from Excel
- CSV Export
- REST API Integration

---

# 🤝 Contributing

Contributions are welcome!

1. Fork the repository
2. Create a feature branch

```bash
git checkout -b feature-name
```

3. Commit changes

```bash
git commit -m "Added new feature"
```

4. Push

```bash
git push origin feature-name
```

5. Open a Pull Request

---

# 📜 License

This project is licensed under the **MIT License**.

---

<div align="center">

### ⭐ If you like this project, don't forget to Star the repository!

Made with ❤️ using Java Swing

</div>