package tracker;

import java.time.LocalDate;

public class Internship {
    private int internshipId;
    private String companyName;
    private String role;
    private double minCgpa;
    private LocalDate deadline;

    public Internship(int internshipId, String companyName, String role, double minCgpa, LocalDate deadline) {
        this.internshipId = internshipId;
        this.companyName = companyName;
        this.role = role;
        this.minCgpa = minCgpa;
        this.deadline = deadline;
    }

    public int getInternshipId() { return internshipId; }
    public String getCompanyName() { return companyName; }
    public String getRole() { return role; }
    public double getMinCgpa() { return minCgpa; }
    public LocalDate getDeadline() { return deadline; }

    @Override
    public String toString() {
        return String.format("ID: %d | Company: %-12s | Role: %-28s | Min CGPA: %.1f | Deadline: %s",
                internshipId, companyName, role, minCgpa, deadline);
    }
}