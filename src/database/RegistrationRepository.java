package database;

import contest.ContestRegistration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class RegistrationRepository {

    public ContestRegistration save(int contestId, int studentId) {
        LocalDateTime now = LocalDateTime.now();
        String status = "Registered";
        String sql = "INSERT INTO registrations (contest_id, student_id, registration_date, registration_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, contestId);
            ps.setInt(2, studentId);
            ps.setString(3, now.toString());
            ps.setString(4, status);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new ContestRegistration(keys.getInt(1), contestId, studentId, now, status);
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not register student: " + e.getMessage());
        }
        return null;
    }

    public boolean hasActiveRegistration(int contestId, int studentId) {
        String sql = "SELECT 1 FROM registrations WHERE contest_id = ? AND student_id = ? AND registration_status = 'Registered'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contestId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error checking registration: " + e.getMessage());
            return false;
        }
    }

    public boolean cancelActiveRegistration(int contestId, int studentId) {
        String sql = "UPDATE registrations SET registration_status = 'Cancelled' " +
                     "WHERE contest_id = ? AND student_id = ? AND registration_status = 'Registered'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contestId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error cancelling registration: " + e.getMessage());
            return false;
        }
    }

    public ContestRegistration findById(int registrationId) {
        String sql = "SELECT registration_id, contest_id, student_id, registration_date, registration_status " +
                     "FROM registrations WHERE registration_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding registration: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<ContestRegistration> findAll() {
        ArrayList<ContestRegistration> list = new ArrayList<>();
        String sql = "SELECT registration_id, contest_id, student_id, registration_date, registration_status " +
                     "FROM registrations ORDER BY registration_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading registrations: " + e.getMessage());
        }
        return list;
    }

    public ArrayList<Integer> findActiveStudentIdsByContestId(int contestId) {
        ArrayList<Integer> ids = new ArrayList<>();
        String sql = "SELECT student_id FROM registrations WHERE contest_id = ? AND registration_status = 'Registered' ORDER BY student_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("student_id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading contest students: " + e.getMessage());
        }
        return ids;
    }

    private ContestRegistration mapRow(ResultSet rs) throws SQLException {
        return new ContestRegistration(
                rs.getInt("registration_id"),
                rs.getInt("contest_id"),
                rs.getInt("student_id"),
                LocalDateTime.parse(rs.getString("registration_date")),
                rs.getString("registration_status")
        );
    }
}