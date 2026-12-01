package tracker;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TrackerService {
    private List<Internship> internshipList = new ArrayList<>();
    private List<Application> applicationList = new ArrayList<>();
    private Map<String, Application> duplicateCheckMap = new HashMap<>();

    public TrackerService() {
        loadDataFromDatabase();
    }

    public void loadDataFromDatabase() {
        internshipList.clear();
        applicationList.clear();
        duplicateCheckMap.clear();

        String internQuery = "SELECT * FROM internships";
        String appQuery = "SELECT a.*, i.company_name FROM applications a " +
                          "JOIN internships i ON a.internship_id = i.internship_id";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(internQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    internshipList.add(new Internship(
                            rs.getInt("internship_id"),
                            rs.getString("company_name"),
                            rs.getString("role"),
                            rs.getDouble("min_cgpa"),
                            rs.getDate("deadline").toLocalDate()
                    ));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(appQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = new Application(
                            rs.getInt("application_id"),
                            rs.getString("student_id"),
                            rs.getString("student_name"),
                            rs.getDouble("student_cgpa"),
                            rs.getInt("internship_id"),
                            rs.getString("company_name"),
                            rs.getString("status"),
                            rs.getDate("submission_date").toLocalDate()
                    );
                    applicationList.add(app);
                    duplicateCheckMap.put(generateKey(app.getStudentId(), app.getInternshipId()), app);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error while loading data: " + e.getMessage());
        }
    }

    private String generateKey(String studentId, int internshipId) {
        return studentId.trim().toUpperCase() + "_" + internshipId;
    }

    public void addInternship(String company, String role, double minCgpa, LocalDate deadline) {
        String sql = "INSERT INTO internships (company_name, role, min_cgpa, deadline) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, company);
            ps.setString(2, role);
            ps.setDouble(3, minCgpa);
            ps.setDate(4, java.sql.Date.valueOf(deadline));
            ps.executeUpdate();
            loadDataFromDatabase();
            System.out.println("Internship opportunity added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding internship: " + e.getMessage());
        }
    }

    public void viewAllInternships() {
        if (internshipList.isEmpty()) {
            System.out.println("No internship opportunities available.");
            return;
        }
        System.out.println("\n--- Available Internship Opportunities ---");
        internshipList.forEach(System.out::println);
    }

    public void registerApplication(String studentId, String studentName, double cgpa, int internshipId)
            throws DuplicateApplicationException {
        
        String key = generateKey(studentId, internshipId);
        if (duplicateCheckMap.containsKey(key)) {
            throw new DuplicateApplicationException("Duplicate Submission Blocked: Student " + studentId +
                    " has already applied for Internship ID " + internshipId);
        }

        Internship selected = internshipList.stream()
                .filter(i -> i.getInternshipId() == internshipId)
                .findFirst()
                .orElse(null);

        if (selected == null) {
            System.out.println("Invalid Internship ID.");
            return;
        }
        if (cgpa < selected.getMinCgpa()) {
            System.out.println("Not Eligible! Required Min CGPA: " + selected.getMinCgpa());
            return;
        }
        if (LocalDate.now().isAfter(selected.getDeadline())) {
            System.out.println("Application Closed! Deadline was: " + selected.getDeadline());
            return;
        }

        String sql = "INSERT INTO applications (student_id, student_name, student_cgpa, internship_id, status, submission_date) " +
                     "VALUES (?, ?, ?, ?, 'Applied', ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            ps.setString(2, studentName);
            ps.setDouble(3, cgpa);
            ps.setInt(4, internshipId);
            ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            loadDataFromDatabase();
            System.out.println("Application submitted successfully! Current Status: Applied");
        } catch (SQLException e) {
            System.out.println("Error submitting application: " + e.getMessage());
        }
    }

    public void updateApplicationStatus(int applicationId, String newStatus) {
        List<String> validStatuses = Arrays.asList("Applied", "Shortlisted", "Interview", "Selected", "Rejected");
        if (!validStatuses.contains(newStatus)) {
            System.out.println("Invalid Status! Allowed: " + validStatuses);
            return;
        }

        String sql = "UPDATE applications SET status = ? WHERE application_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, applicationId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                loadDataFromDatabase();
                System.out.println("Application ID " + applicationId + " updated to: " + newStatus);
            } else {
                System.out.println("Application ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
        }
    }

    public void searchApplications(String keyword) {
        List<Application> results = applicationList.stream()
                .filter(a -> a.getCompanyName().equalsIgnoreCase(keyword) ||
                             a.getStatus().equalsIgnoreCase(keyword) ||
                             a.getSubmissionDate().toString().equals(keyword))
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("No matching applications found for: " + keyword);
        } else {
            System.out.println("\n--- Search Results ---");
            results.forEach(System.out::println);
        }
    }

    public void sortApplications(int criteria) {
        List<Application> sortedList = new ArrayList<>(applicationList);

        switch (criteria) {
            case 1:
                sortedList.sort(Comparator.comparing(Application::getCompanyName, String.CASE_INSENSITIVE_ORDER));
                System.out.println("\n--- Applications Sorted by Company ---");
                break;
            case 2:
                sortedList.sort(Comparator.comparing(Application::getStatus));
                System.out.println("\n--- Applications Sorted by Status ---");
                break;
            case 3:
                sortedList.sort(Comparator.comparing(Application::getSubmissionDate).reversed());
                System.out.println("\n--- Applications Sorted by Submission Date ---");
                break;
            default:
                System.out.println("Invalid sort option.");
                return;
        }
        sortedList.forEach(System.out::println);
    }

    public void generateSummaryReport() {
        long total = applicationList.size();
        if (total == 0) {
            System.out.println("No applications recorded yet to generate summary.");
            return;
        }

        long appliedCount = applicationList.stream().filter(a -> a.getStatus().equalsIgnoreCase("Applied")).count();
        long shortlistedCount = applicationList.stream().filter(a -> a.getStatus().equalsIgnoreCase("Shortlisted")).count();
        long interviewCount = applicationList.stream().filter(a -> a.getStatus().equalsIgnoreCase("Interview")).count();
        long selectedCount = applicationList.stream().filter(a -> a.getStatus().equalsIgnoreCase("Selected")).count();
        long rejectedCount = applicationList.stream().filter(a -> a.getStatus().equalsIgnoreCase("Rejected")).count();

        long pendingCount = applicationList.stream()
                .filter(a -> !a.getStatus().equalsIgnoreCase("Selected") && !a.getStatus().equalsIgnoreCase("Rejected"))
                .count();

        double selectionRate = (selectedCount * 100.0) / total;

        System.out.println("\n==============================================");
        System.out.println("       PLACEMENT PROGRESS SUMMARY REPORT      ");
        System.out.println("==============================================");
        System.out.println("Total Applications Submitted : " + total);
        System.out.println("  - Applied                  : " + appliedCount);
        System.out.println("  - Shortlisted              : " + shortlistedCount);
        System.out.println("  - In Interview Stage       : " + interviewCount);
        System.out.println("  - Final Selected           : " + selectedCount);
        System.out.println("  - Rejected                 : " + rejectedCount);
        System.out.println("----------------------------------------------");
        System.out.println("Total Pending Applications   : " + pendingCount);
        System.out.printf("Overall Selection Rate       : %.2f%%\n", selectionRate);
        System.out.println("==============================================");
    }
}