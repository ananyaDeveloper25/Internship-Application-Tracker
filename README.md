# JAVA-P010: Internship Application Tracker

A console-based Java application connected to a MySQL 8.0 database for managing campus internship drives, validating student eligibility, blocking duplicate submissions, tracking application statuses across selection rounds, and generating placement summary reports.

---

## Key Features

- **Internship Drive Management:** Add new company drives with role, minimum CGPA cut-off, and application deadlines, and view all active listings in an aligned console format.
- **Automated Eligibility Validation:** Automatically checks that the applicant's CGPA meets or exceeds `min_cgpa` and that the current date is on or before the drive's `deadline`.
- **Two-Layer Duplicate Prevention:** Blocks duplicate submissions for the same `(Student ID, Internship ID)` pair in $O(1)$ time using an in-memory `HashMap` backed by a MySQL `UNIQUE` constraint and a custom checked `DuplicateApplicationException`.
- **Lifecycle Status Tracking:** Supports controlled status updates across `Applied`, `Shortlisted`, `Interview`, `Selected`, and `Rejected`.
- **Search & Dynamic Sorting:** Filter applications case-insensitively by company name, status, or submission date (`YYYY-MM-DD`) via the Java Stream API, and sort records dynamically using `Comparator`.
- **Placement Progress Summary Report:** Calculates total applications, stage-wise counts, total pending applications, and overall selection rate percentage.

---

## Tech Stack & Java Concepts

- **Language:** Java (JDK 21)
- **Database:** MySQL 8.0 (`mysql-connector-j`)
- **IDE:** Eclipse IDE for Java Developers
- **Core Concepts Demonstrated:**
  - **OOP & Encapsulation:** Domain models (`Internship`, `Application`) with private fields, getters, and controlled setters.
  - **Collections Framework:** `ArrayList` for sequential record storage, `HashMap` for $O(1)$ composite-key duplicate lookup (`STUDENTID_INTERNSHIPID`), and `Comparator` with method references for sorting.
  - **Custom Exception Handling:** Checked `DuplicateApplicationException` along with input validation (`NumberFormatException`, `DateTimeParseException`).
  - **JDBC:** Parameterized queries using `PreparedStatement`, SQL `JOIN`, and `try-with-resources` for safe resource management.
  - **Java Stream API:** Declarative filtering (`filter`, `findFirst`, `collect`) and aggregation (`count`).

---

## Project Structure

```text
JAVA-P010-Internship-Application-Tracker/
├── src/
│   └── tracker/
│       ├── Main.java                          # Console menu UI & input exception handling
│       ├── TrackerService.java                # Business rules, JDBC ops, Streams & sorting
│       ├── Internship.java                    # Internship drive entity model
│       ├── Application.java                   # Student application entity model
│       ├── DBConnection.java                  # MySQL JDBC connection utility
│       └── DuplicateApplicationException.java # Custom checked exception
├── schema.sql                                 # Database & table creation + sample seed data
└── README.md
