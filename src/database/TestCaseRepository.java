package database;

import models.TestCase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** JDBC persistence for test cases belonging to a problem. */
public class TestCaseRepository {

    public TestCase save(int problemId, TestCase testCase) {
        String sql = "INSERT INTO test_cases (problem_id, input, expected_output, marks) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, problemId);
            statement.setString(2, testCase.getInput());
            statement.setString(3, testCase.getExpectedOutput());
            statement.setDouble(4, testCase.getMarks());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return new TestCase(keys.getInt(1), testCase.getInput(),
                        testCase.getExpectedOutput(), testCase.getMarks());
            }
        } catch (SQLException e) {
            System.out.println("Could not save test case: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<TestCase> findByProblemId(int problemId) {
        ArrayList<TestCase> cases = new ArrayList<>();
        String sql = "SELECT test_case_id, input, expected_output, marks FROM test_cases WHERE problem_id = ? ORDER BY test_case_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, problemId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) cases.add(new TestCase(result.getInt("test_case_id"),
                        result.getString("input"), result.getString("expected_output"), result.getDouble("marks")));
            }
        } catch (SQLException e) {
            System.out.println("Could not load test cases: " + e.getMessage());
        }
        return cases;
    }
}
