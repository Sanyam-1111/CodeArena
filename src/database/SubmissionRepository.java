package database;

import models.Submission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

/** JDBC persistence for source submissions. Source is stored in the database text column. */
public class SubmissionRepository {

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

    public Submission findById(int submissionId) {
        String sql = "SELECT submission_id, student_id, contest_id, problem_id, source_code, submission_time FROM submissions WHERE submission_id = ?";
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
        String sql = "SELECT submission_id, student_id, contest_id, problem_id, source_code, submission_time FROM submissions ORDER BY submission_id";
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
        return new Submission(result.getInt("submission_id"), result.getInt("student_id"),
                result.getInt("contest_id"), result.getInt("problem_id"), result.getString("source_code"),
                LocalDateTime.parse(result.getString("submission_time")));
    }
}
