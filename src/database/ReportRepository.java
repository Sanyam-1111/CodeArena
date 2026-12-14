package database;

import models.SimilarityMatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ReportRepository {
    public void saveFlaggedMatches(List<SimilarityMatch> matches) {
        if (matches.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO reports (submission_id_a, submission_id_b, similarity_percent) "
                + "VALUES (?, ?, ?) AS incoming ON DUPLICATE KEY UPDATE "
                + "similarity_percent = incoming.similarity_percent";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            try {
                for (SimilarityMatch match : matches) {
                    int first = match.getSubmissionIdA();
                    int second = match.getSubmissionIdB();
                    statement.setInt(1, Math.min(first, second));
                    statement.setInt(2, Math.max(first, second));
                    statement.setDouble(3, match.getSimilarityPercentage());
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Flagged similarity matches could not be saved.", e);
        }
    }
}
