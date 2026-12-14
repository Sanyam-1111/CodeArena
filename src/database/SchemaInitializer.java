package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {

    public static void initialize() {
        String createStudents =
                "CREATE TABLE IF NOT EXISTS students (" +
                "student_id INT PRIMARY KEY, " +
                "name VARCHAR(150) NOT NULL, " +
                "email VARCHAR(255) NOT NULL UNIQUE" +
                ");";

        String createContests =
                "CREATE TABLE IF NOT EXISTS contests (" +
                "contest_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "contest_name VARCHAR(200) NOT NULL, " +
                "description TEXT NOT NULL, " +
                "start_time VARCHAR(50) NOT NULL, " +
                "end_time VARCHAR(50) NOT NULL" +
                ");";

        String createRegistrations =
                "CREATE TABLE IF NOT EXISTS registrations (" +
                "registration_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "contest_id INT NOT NULL, " +
                "student_id INT NOT NULL, " +
                "registration_date VARCHAR(50) NOT NULL, " +
                "registration_status VARCHAR(20) NOT NULL CHECK (registration_status IN ('Registered', 'Cancelled')), " +
                "active_lock TINYINT GENERATED ALWAYS AS (IF(registration_status = 'Registered', 1, NULL)) STORED, " +
                "UNIQUE KEY uq_active_registration (contest_id, student_id, active_lock), " +
                "FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE, " +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                ");";

        // Shared tables for Member 2 and Member 3
        String createProblems =
                "CREATE TABLE IF NOT EXISTS problems (" +
                "problem_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "contest_id INT NOT NULL, " +
                "problem_title VARCHAR(200) NOT NULL, " +
                "description TEXT NOT NULL, " +
                "difficulty VARCHAR(20) NOT NULL, " +
                "max_score INT NOT NULL, " +
                "sample_input TEXT, " +
                "sample_output TEXT, " +
                "FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE" +
                ");";

        String createTestCases =
                "CREATE TABLE IF NOT EXISTS test_cases (" +
                "test_case_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "problem_id INT NOT NULL, " +
                "input TEXT NOT NULL, " +
                "expected_output TEXT NOT NULL, " +
                "marks DOUBLE NOT NULL, " +
                "FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE" +
                ");";

        String createSubmissions =
                "CREATE TABLE IF NOT EXISTS submissions (" +
                "submission_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "student_id INT NOT NULL, " +
                "contest_id INT NOT NULL, " +
                "problem_id INT NOT NULL, " +
                "source_code TEXT NOT NULL, " +
                "submission_time VARCHAR(50) NOT NULL, " +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE, " +
                "FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE, " +
                "FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE" +
                ");";

        String createEvaluationResults =
                "CREATE TABLE IF NOT EXISTS evaluation_results (" +
                "submission_id INT PRIMARY KEY, " +
                "total_test_cases INT NOT NULL, " +
                "passed_test_cases INT NOT NULL, " +
                "failed_test_cases INT NOT NULL, " +
                "score DOUBLE NOT NULL, " +
                "status VARCHAR(20) NOT NULL, " +
                "evaluation_time BIGINT NOT NULL, " +
                "FOREIGN KEY (submission_id) REFERENCES submissions(submission_id) ON DELETE CASCADE" +
                ");";

        String createReports =
                "CREATE TABLE IF NOT EXISTS reports (" +
                "submission_id_a INT NOT NULL, " +
                "submission_id_b INT NOT NULL, " +
                "similarity_percent DOUBLE NOT NULL, " +
                "PRIMARY KEY (submission_id_a, submission_id_b), " +
                "FOREIGN KEY (submission_id_a) REFERENCES submissions(submission_id) ON DELETE CASCADE, " +
                "FOREIGN KEY (submission_id_b) REFERENCES submissions(submission_id) ON DELETE CASCADE" +
                ");";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createStudents);
            stmt.execute(createContests);
            stmt.execute(createRegistrations);
            stmt.execute(createProblems);
            stmt.execute(createTestCases);
            stmt.execute(createSubmissions);
            stmt.execute(createEvaluationResults);
            stmt.execute(createReports);
        } catch (SQLException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
        }
    }
}
