package model;

import java.time.LocalDate;

public class Student extends User {
    private String rollNumber;
    private String phoneNumber;
    private String department;
    private String course;
    private int semester;
    private String profilePicture;
    private int xp;
    private int streak;
    private LocalDate lastStreakDate;

    public Student() {
        setRole("STUDENT");
    }

    public Student(String id, String name, String email, String passwordHash, 
                   String rollNumber, String phoneNumber, String department, 
                   String course, int semester, String profilePicture) {
        super(id, name, email, passwordHash, "STUDENT");
        this.rollNumber = rollNumber;
        this.phoneNumber = phoneNumber;
        this.department = department;
        this.course = course;
        this.semester = semester;
        this.profilePicture = profilePicture;
        this.xp = 0;
        this.streak = 0;
    }

    // Getters and Setters
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public LocalDate getLastStreakDate() { return lastStreakDate; }
    public void setLastStreakDate(LocalDate lastStreakDate) { this.lastStreakDate = lastStreakDate; }
}
