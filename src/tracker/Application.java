package tracker;

import java.time.LocalDate;

public class Application {
    private int applicationId;
    private String studentId;
    private String studentName;
    private double studentCgpa;
    private int internshipId;
    private String companyName;
    private String status;
    private LocalDate submissionDate;

    public Application(int applicationId, String studentId, String studentName, double studentCgpa,
                       int internshipId, String companyName, String status, LocalDate submissionDate) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentCgpa = studentCgpa;
        this.internshipId = internshipId;
        this.companyName = companyName;
        this.status = status;
        this.submissionDate = submissionDate;
    }

    public int getApplicationId() { return applicationId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public double getStudentCgpa() { return studentCgpa; }
    public int getInternshipId() { return internshipId; }
    public String getCompanyName() { return companyName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getSubmissionDate() { return submissionDate; }

    @Override
    public String toString() {
        return String.format("AppID: %d | Student: %s (%s) | Company: %-12s | Status: %-12s | Date: %s",
                applicationId, studentName, studentId, companyName, status, submissionDate);
    }
}