package database;

import models.EvaluationResult;
import models.Submission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

/** JDBC persistence for submissions and their evaluation results. */
public class SubmissionRepository {
    private static final String SELECT_SUBMISSIONS =
            "SELECT s.submission_id, s.student_id, s.contest_id, s.problem_id, s.source_code, s.submission_time, "
            + "e.submission_id AS evaluated_submission_id, e.total_test_cases, e.passed_test_cases, "
            + "e.failed_test_cases, e.score, e.status, e.evaluation_time "
            + "FROM submissions s LEFT JOIN evaluation_results e ON e.submission_id = s.submission_id";

    public Submission save(Submission submission) {
        // The join also prevents attaching a valid problem to the wrong contest.
        String sql = "INSERT INTO submissions (student_id, contest_id, problem_id, source_code, submission_time) "
                + "SELECT ?, ?, p.problem_id, ?, ? FROM problems p WHERE p.problem_id = ? AND p.contest_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, submission.getStudentId());
            statement.setInt(2, submission.getContestId());
            statement.setString(3, submission.getSourceCode());
            statement.setString(4, submission.getSubmissionTime().toString());
            statement.setInt(5, submission.getProblemId());
            statement.setInt(6, submission.getContestId());
            if (statement.executeUpdate() == 0) return null;
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return new Submission(keys.getInt(1), submission.getStudentId(),
                        submission.getContestId(), submission.getProblemId(), submission.getSourceCode(),
                        submission.getSubmissionTime());
            }
        } catch (SQLException e) {
            System.out.println("Could not save submission: " + e.getMessage());
        }
        return null;
    }

    public boolean saveEvaluationResult(int submissionId, EvaluationResult result) {
        String sql = "INSERT INTO evaluation_results (submission_id, total_test_cases, passed_test_cases, "
                + "failed_test_cases, score, status, evaluation_time) VALUES (?, ?, ?, ?, ?, ?, ?) AS incoming "
                + "ON DUPLICATE KEY UPDATE total_test_cases = incoming.total_test_cases, "
                + "passed_test_cases = incoming.passed_test_cases, failed_test_cases = incoming.failed_test_cases, "
                + "score = incoming.score, status = incoming.status, evaluation_time = incoming.evaluation_time";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, submissionId);
            statement.setInt(2, result.getTotalTestCases());
            statement.setInt(3, result.getPassedTestCases());
            statement.setInt(4, result.getFailedTestCases());
            statement.setDouble(5, result.getScore());
            statement.setString(6, result.getStatus());
            statement.setLong(7, result.getEvaluationTime());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Could not save evaluation result: " + e.getMessage());
            return false;
        }
    }

    public Submission findById(int submissionId) {
        String sql = SELECT_SUBMISSIONS + " WHERE s.submission_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, submissionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRow(result) : null;
            }
        } catch (SQLException e) {
            System.out.println("Could not find submission: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Submission> findAll() {
        ArrayList<Submission> submissions = new ArrayList<>();
        String sql = SELECT_SUBMISSIONS + " ORDER BY s.submission_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) submissions.add(mapRow(result));
        } catch (SQLException e) {
            System.out.println("Could not load submissions: " + e.getMessage());
        }
        return submissions;
    }

    private Submission mapRow(ResultSet result) throws SQLException {
        Submission submission = new Submission(result.getInt("submission_id"), result.getInt("student_id"),
                result.getInt("contest_id"), result.getInt("problem_id"), result.getString("source_code"),
                LocalDateTime.parse(result.getString("submission_time")));
        if (result.getObject("evaluated_submission_id") != null) {
            submission.setEvaluationResult(new EvaluationResult(
                    result.getInt("total_test_cases"), result.getInt("passed_test_cases"),
                    result.getInt("failed_test_cases"), result.getDouble("score"),
                    result.getString("status"), result.getLong("evaluation_time")));
        }
        return submission;
    }
}
