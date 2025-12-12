import java.sql.*;
import java.util.*;


public class CampusConnect {

    static Scanner sc = new Scanner(System.in);

    // ======== DATABASE CONNECTION ==========

    private static final String URL = "jdbc:mysql://localhost:3306/campus_connect";
    private static final String USER = "root";      // change if needed
    private static final String PASS = "drashya@2662";          // add password if set

    static Connection conn;

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);

            while (true) {
                System.out.println("\n===== CAMPUS CONNECT =====");
                System.out.println("1. User Section");
                System.out.println("2. Admin Section");
                System.out.println("3. Exit");
                System.out.print("Enter option: ");
                int ch = sc.nextInt();
                sc.nextLine();

                switch (ch) {
                    case 1 -> userSection();
                    case 2 -> adminSection();
                    case 3 -> {
                        System.out.println("Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== USER SECTION =====================

    static void userSection() {
        while (true) {
            System.out.println("\n===== USER MENU =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Back");
            System.out.print("Enter option: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> registerUser();
                case 2 -> loginUser();
                case 3 -> { return; }
                default -> System.out.println("Invalid!");
            }
        }
    }

    // REGISTER
    static void registerUser() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Roll No: ");
            String roll = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO students(name, rollNo) VALUES(?, ?)"
            );
            pst.setString(1, name);
            pst.setString(2, roll);
            pst.executeUpdate();

            System.out.println("Registration Successful!");

        } catch (Exception e) {
            System.out.println("Error: Roll No already exists!");
        }
    }

    // LOGIN
    static void loginUser() {
        try {
            System.out.print("Enter Roll No: ");
            String roll = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM students WHERE rollNo = ?"
            );
            pst.setString(1, roll);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                userDashboard(name, roll);
            } else {
                System.out.println("User not found!");
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    // USER DASHBOARD
    static void userDashboard(String name, String rollNo) {
        while (true) {
            System.out.println("\n===== USER DASHBOARD (" + name + ") =====");
            System.out.println("1. Add To-Do");
            System.out.println("2. View To-Do");
            System.out.println("3. Upload Notes");
            System.out.println("4. View Notes");
            System.out.println("5. View Assignments");
            System.out.println("6. View Exam Timetable");
            System.out.println("7. View Marking Schemes");
            System.out.println("8. View Attendance");
            System.out.println("9. Logout");
            System.out.print("Choice: ");

            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> addTodo(rollNo);
                case 2 -> viewTodo(rollNo);
                case 3 -> uploadNotes(rollNo);
                case 4 -> viewNotes();
                case 5 -> viewAssignments();
                case 6 -> viewTimetable();
                case 7 -> viewMarkingSchemes();
                case 8 -> viewAttendance(rollNo);
                case 9 -> { return; }
                default -> System.out.println("Invalid!");
            }
        }
    }

    // ADD TODO
    static void addTodo(String roll) {
        try {
            System.out.print("Enter Task: ");
            String task = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO todos(rollNo, task) VALUES (?, ?)"
            );
            pst.setString(1, roll);
            pst.setString(2, task);
            pst.executeUpdate();

            System.out.println("Task Added!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    // VIEW TODO
    static void viewTodo(String roll) {
        try {
            System.out.println("\n===== YOUR TO-DO LIST =====");

            PreparedStatement pst = conn.prepareStatement(
                "SELECT task FROM todos WHERE rollNo = ?"
            );
            pst.setString(1, roll);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                System.out.println("- " + rs.getString("task"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    // UPLOAD NOTES
    static void uploadNotes(String roll) {
        try {
            System.out.print("Title: ");
            String title = sc.nextLine();
            System.out.print("Content: ");
            String content = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO notes(rollNo, title, content) VALUES (?, ?, ?)"
            );
            pst.setString(1, roll);
            pst.setString(2, title);
            pst.setString(3, content);

            pst.executeUpdate();
            System.out.println("Notes Uploaded!");

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewNotes() {
        try {
            System.out.println("\n===== NOTES =====");

            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM notes");

            while (rs.next()) {
                System.out.println(rs.getString("title") + " : " + rs.getString("content"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewAssignments() {
        try {
            System.out.println("\n===== ASSIGNMENTS =====");

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM assignments");

            while (rs.next()) {
                System.out.println(rs.getString("title") + 
                    " | Deadline: " + rs.getString("deadline"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewTimetable() {
        try {
            System.out.println("\n===== EXAM TIMETABLE =====");

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM timetable");

            while (rs.next()) {
                System.out.println(rs.getString("examName") + " on " + rs.getString("date"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewMarkingSchemes() {
        try {
            System.out.println("\n===== MARKING SCHEMES =====");

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM marking_scheme");

            while (rs.next()) {
                System.out.println(rs.getString("subject") + " : " + rs.getString("scheme"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewAttendance(String roll) {
    try {
        int total = 0, present = 0, absent = 0;

        System.out.println("\n===== ATTENDANCE REPORT =====");

        PreparedStatement pst = conn.prepareStatement(
            "SELECT * FROM attendance WHERE rollNo = ?"
        );
        pst.setString(1, roll);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            boolean isPresent = rs.getBoolean("present");
            total++;

            if (isPresent) present++;
            else absent++;

            System.out.println(rs.getString("date") + " : " + 
                (isPresent ? "Present" : "Absent"));
        }

        if (total == 0) {
            System.out.println("No attendance records found.");
            return;
        }

        double percent = (present * 100.0) / total;

        System.out.println("\n----- SUMMARY -----");
        System.out.println("Total Classes : " + total);
        System.out.println("Present       : " + present);
        System.out.println("Absent        : " + absent);
        System.out.printf("Attendance    : %.2f%%\n", percent);

    } catch (Exception e) {
        e.printStackTrace();
    }
}


    // ===================== ADMIN SECTION =====================

    static void adminSection() {
        System.out.print("Enter Admin Password: ");
        String pass = sc.nextLine();

        if (!pass.equals("default")) {
            System.out.println("Wrong password!");
            return;
        }

        adminDashboard();
    }

    static void adminDashboard() {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add Assignment");
            System.out.println("2. Add Exam Timetable");
            System.out.println("3. Add Marking Scheme");
            System.out.println("4. Add Attendance");
            System.out.println("5. View All Attendance");
            System.out.println("6. Back");
            System.out.print("Enter choice: ");

            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> addAssignment();
                case 2 -> addTimetable();
                case 3 -> addMarkingScheme();
                case 4 -> addAttendance();
                case 5 -> viewAllAttendance();
                case 6 -> { return; }
                default -> System.out.println("Invalid!");
            }
        }
    }

    static void addAssignment() {
        try {
            System.out.print("Title: ");
            String title = sc.nextLine();
            System.out.print("Deadline: ");
            String deadline = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO assignments(title, deadline) VALUES (?, ?)"
            );
            pst.setString(1, title);
            pst.setString(2, deadline);

            pst.executeUpdate();

            System.out.println("Assignment Added!");

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void addTimetable() {
        try {
            System.out.print("Exam Name: ");
            String name = sc.nextLine();
            System.out.print("Date: ");
            String date = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO timetable(examName, date) VALUES (?, ?)"
            );
            pst.setString(1, name);
            pst.setString(2, date);

            pst.executeUpdate();
            System.out.println("Timetable Added!");

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void addMarkingScheme() {
        try {
            System.out.print("Subject: ");
            String sub = sc.nextLine();
            System.out.print("Scheme: ");
            String scheme = sc.nextLine();

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO marking_scheme(subject, scheme) VALUES (?, ?)"
            );
            pst.setString(1, sub);
            pst.setString(2, scheme);

            pst.executeUpdate();
            System.out.println("Scheme Added!");

        } catch (Exception e) { e.printStackTrace(); }
    }

    static void addAttendance() {
    try {
        // Admin enters DATE first
        System.out.print("Date (YYYY-MM-DD): ");
        String date = sc.nextLine();

        // Then enter roll number
        System.out.print("Student Roll No: ");
        String roll = sc.nextLine();

        // Then enter present/absent
        System.out.print("Present? (yes/no): ");
        boolean present = sc.nextLine().equalsIgnoreCase("yes");

        // Insert into DB
        PreparedStatement pst = conn.prepareStatement(
            "INSERT INTO attendance(rollNo, date, present) VALUES (?, ?, ?)"
        );
        pst.setString(1, roll);
        pst.setString(2, date);
        pst.setBoolean(3, present);

        pst.executeUpdate();
        System.out.println("Attendance Added!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}


    static void viewAllAttendance() {
        try {
            System.out.println("\n===== ALL ATTENDANCE =====");

            ResultSet rs = conn.createStatement()
                               .executeQuery("SELECT * FROM attendance");

            while (rs.next()) {
                System.out.println(
                    rs.getString("rollNo") + " | " +
                    rs.getString("date") + " | " +
                    (rs.getBoolean("present") ? "Present" : "Absent"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }
}


