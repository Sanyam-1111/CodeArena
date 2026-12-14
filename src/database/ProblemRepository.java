package database;

import contest.Problem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** JDBC persistence for contest problems. */
public class ProblemRepository {

    public Problem save(Problem problem) {
        String sql = "INSERT INTO problems (contest_id, problem_title, description, difficulty, max_score, sample_input, sample_output) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, problem);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Problem(keys.getInt(1), problem.getContestId(), problem.getProblemTitle(),
                            problem.getDescription(), problem.getDifficulty(), problem.getMaxScore(),
                            problem.getSampleInput(), problem.getSampleOutput());
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not save problem: " + e.getMessage());
        }
        return null;
    }

    public Problem findById(int problemId) {
        String sql = "SELECT problem_id, contest_id, problem_title, description, difficulty, max_score, sample_input, sample_output FROM problems WHERE problem_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, problemId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRow(result) : null;
            }
        } catch (SQLException e) {
            System.out.println("Could not find problem: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Problem> findAll() {
        ArrayList<Problem> problems = new ArrayList<>();
        String sql = "SELECT problem_id, contest_id, problem_title, description, difficulty, max_score, sample_input, sample_output FROM problems ORDER BY problem_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) problems.add(mapRow(result));
        } catch (SQLException e) {
            System.out.println("Could not load problems: " + e.getMessage());
        }
        return problems;
    }

    public ArrayList<Problem> findByContestId(int contestId) {
        ArrayList<Problem> problems = new ArrayList<>();
        String sql = "SELECT problem_id, contest_id, problem_title, description, difficulty, max_score, sample_input, sample_output FROM problems WHERE contest_id = ? ORDER BY problem_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, contestId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) problems.add(mapRow(result));
            }
        } catch (SQLException e) {
            System.out.println("Could not load contest problems: " + e.getMessage());
        }
        return problems;
    }

    public boolean update(Problem problem) {
        String sql = "UPDATE problems SET problem_title = ?, description = ?, difficulty = ?, max_score = ?, sample_input = ?, sample_output = ? WHERE problem_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, problem.getProblemTitle());
            statement.setString(2, problem.getDescription());
            statement.setString(3, problem.getDifficulty());
            statement.setInt(4, problem.getMaxScore());
            statement.setString(5, problem.getSampleInput());
            statement.setString(6, problem.getSampleOutput());
            statement.setInt(7, problem.getProblemId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Could not update problem: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int problemId) {
        String sql = "DELETE FROM problems WHERE problem_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, problemId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Could not delete problem: " + e.getMessage());
            return false;
        }
    }

    private void bind(PreparedStatement statement, Problem problem) throws SQLException {
        statement.setInt(1, problem.getContestId());
        statement.setString(2, problem.getProblemTitle());
        statement.setString(3, problem.getDescription());
        statement.setString(4, problem.getDifficulty());
        statement.setInt(5, problem.getMaxScore());
        statement.setString(6, problem.getSampleInput());
        statement.setString(7, problem.getSampleOutput());
    }

    private Problem mapRow(ResultSet result) throws SQLException {
        return new Problem(result.getInt("problem_id"), result.getInt("contest_id"),
                result.getString("problem_title"), result.getString("description"),
                result.getString("difficulty"), result.getInt("max_score"),
                result.getString("sample_input"), result.getString("sample_output"));
    }
}
