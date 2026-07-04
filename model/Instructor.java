package model;

public class Instructor extends User {
    private String department;
    private String qualification;

    public Instructor() {
        setRole("INSTRUCTOR");
    }

    public Instructor(String id, String name, String email, String passwordHash, 
                      String department, String qualification) {
        super(id, name, email, passwordHash, "INSTRUCTOR");
        this.department = department;
        this.qualification = qualification;
    }

    // Getters and Setters
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
