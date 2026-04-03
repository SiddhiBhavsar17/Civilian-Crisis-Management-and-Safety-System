package com.crisis.dao;

import com.crisis.model.Alert;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Alert entity.
 */
public class AlertDao {

    public List<Alert> findAll() {
        List<Alert> list = new ArrayList<>();
        String sql = "SELECT * FROM Alerts ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Alert> findByUserId(int userId) {
        List<Alert> list = new ArrayList<>();
        String sql = "SELECT * FROM Alerts WHERE user_id = ? OR user_id IS NULL ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Alert> findUnacknowledged(int userId) {
        List<Alert> list = new ArrayList<>();
        String sql = "SELECT * FROM Alerts WHERE acknowledged = FALSE AND (user_id = ? OR user_id IS NULL) ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean create(Alert alert) {
        String sql = "INSERT INTO Alerts (event_id, user_id, alert_type, message, severity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setObject(1, alert.getEventId());
            stmt.setObject(2, alert.getUserId());
            stmt.setString(3, alert.getAlertType().name());
            stmt.setString(4, alert.getMessage());
            stmt.setString(5, alert.getSeverity().name());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) alert.setAlertId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean acknowledge(int alertId) {
        String sql = "UPDATE Alerts SET acknowledged = TRUE WHERE alert_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, alertId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Alert mapResultSet(ResultSet rs) throws SQLException {
        Alert a = new Alert();
        a.setAlertId(rs.getInt("alert_id"));
        int ei = rs.getInt("event_id");
        a.setEventId(rs.wasNull() ? null : ei);
        int ui = rs.getInt("user_id");
        a.setUserId(rs.wasNull() ? null : ui);
        a.setAlertType(Alert.AlertType.valueOf(rs.getString("alert_type")));
        a.setMessage(rs.getString("message"));
        a.setSeverity(Alert.Severity.valueOf(rs.getString("severity")));
        a.setAcknowledged(rs.getBoolean("acknowledged"));
        Timestamp t = rs.getTimestamp("created_at");
        a.setCreatedAt(t != null ? t.toLocalDateTime() : null);
        return a;
    }
}
