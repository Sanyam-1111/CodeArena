package database;

import contest.Contest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ContestRepository {

    public Contest save(String name, String description, LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "INSERT INTO contests (contest_name, description, start_time, end_time) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setString(3, startTime.toString());
            ps.setString(4, endTime.toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new Contest(id, name, description, startTime, endTime);
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not save contest: " + e.getMessage());
        }
        return null;
    }

    public Contest findById(int contestId) {
        String sql = "SELECT contest_id, contest_name, description, start_time, end_time FROM contests WHERE contest_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding contest: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Contest> findAll() {
        ArrayList<Contest> list = new ArrayList<>();
        String sql = "SELECT contest_id, contest_name, description, start_time, end_time FROM contests ORDER BY contest_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading contests: " + e.getMessage());
        }
        return list;
    }

    public boolean update(Contest contest) {
        String sql = "UPDATE contests SET contest_name = ?, description = ?, start_time = ?, end_time = ? WHERE contest_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, contest.getContestName());
            ps.setString(2, contest.getDescription());
            ps.setString(3, contest.getStartTime().toString());
            ps.setString(4, contest.getEndTime().toString());
            ps.setInt(5, contest.getContestId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Could not update contest: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int contestId) {
        String sql = "DELETE FROM contests WHERE contest_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Could not delete contest: " + e.getMessage());
            return false;
        }
    }

    private Contest mapRow(ResultSet rs) throws SQLException {
        return new Contest(
                rs.getInt("contest_id"),
                rs.getString("contest_name"),
                rs.getString("description"),
                LocalDateTime.parse(rs.getString("start_time")),
                LocalDateTime.parse(rs.getString("end_time"))
        );
    }
}