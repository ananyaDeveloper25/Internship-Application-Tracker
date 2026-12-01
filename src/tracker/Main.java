package tracker;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TrackerService service = new TrackerService();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== JAVA-P010: INTERNSHIP APPLICATION TRACKER ===");
            System.out.println("1. Add Internship Opportunity");
            System.out.println("2. View All Internships");
            System.out.println("3. Apply for Internship");
            System.out.println("4. Update Application Status");
            System.out.println("5. Search Applications (Company / Status / Date)");
            System.out.println("6. Sort Applications (Company / Status / Date)");
            System.out.println("7. Generate Placement & Selection-Rate Summary");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        System.out.print("Company Name: ");
                        String company = sc.nextLine();
                        System.out.print("Role: ");
                        String role = sc.nextLine();
                        System.out.print("Minimum CGPA: ");
                        double minCgpa = Double.parseDouble(sc.nextLine());
                        System.out.print("Deadline (YYYY-MM-DD): ");
                        LocalDate deadline = LocalDate.parse(sc.nextLine());
                        service.addInternship(company, role, minCgpa, deadline);
                        break;

                    case 2:
                        service.viewAllInternships();
                        break;

                    case 3:
                        service.viewAllInternships();
                        System.out.print("Student ID (e.g., 23BCS101): ");
                        String sId = sc.nextLine();
                        System.out.print("Student Name: ");
                        String sName = sc.nextLine();
                        System.out.print("Current CGPA: ");
                        double cgpa = Double.parseDouble(sc.nextLine());
                        System.out.print("Internship ID to apply: ");
                        int iId = Integer.parseInt(sc.nextLine());
                        service.registerApplication(sId, sName, cgpa, iId);
                        break;

                    case 4:
                        System.out.print("Enter Application ID: ");
                        int appId = Integer.parseInt(sc.nextLine());
                        System.out.print("New Status (Applied / Shortlisted / Interview / Selected / Rejected): ");
                        String status = sc.nextLine();
                        service.updateApplicationStatus(appId, status);
                        break;

                    case 5:
                        System.out.print("Enter Company Name, Status, or Date (YYYY-MM-DD): ");
                        String keyword = sc.nextLine();
                        service.searchApplications(keyword);
                        break;

                    case 6:
                        System.out.println("Sort by: 1. Company Name | 2. Status | 3. Submission Date");
                        int sortChoice = Integer.parseInt(sc.nextLine());
                        service.sortApplications(sortChoice);
                        break;

                    case 7:
                        service.generateSummaryReport();
                        break;

                    case 8:
                        System.out.println("Exiting Internship Application Tracker. Goodbye!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice! Please select 1-8.");
                }
            } catch (DuplicateApplicationException e) {
                System.out.println("[ALERT] " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("[INPUT ERROR] Please enter valid numbers/dates (YYYY-MM-DD).");
            }
        }
    }
}