package com.crisis.dao;

import com.crisis.model.CrisisEvent;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CrisisEvent entity.
 */
public class CrisisEventDao {

    public List<CrisisEvent> findAll() {
        List<CrisisEvent> list = new ArrayList<>();
        String sql = "SELECT * FROM CrisisEvents ORDER BY reported_at DESC";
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

    public List<CrisisEvent> findActive() {
        List<CrisisEvent> list = new ArrayList<>();
        String sql = "SELECT * FROM CrisisEvents WHERE status = 'ACTIVE' ORDER BY severity DESC, reported_at DESC";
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

    public List<CrisisEvent> findBySeverity(CrisisEvent.Severity severity) {
        List<CrisisEvent> list = new ArrayList<>();
        String sql = "SELECT * FROM CrisisEvents WHERE severity = ? AND status = 'ACTIVE'";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, severity.name());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<CrisisEvent> findByRegion(double lat, double lng, double radiusKm) {
        List<CrisisEvent> list = new ArrayList<>();
        // Approximate: 1 degree ≈ 111 km at equator
        double degLat = radiusKm / 111.0;
        double degLng = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
        String sql = "SELECT * FROM CrisisEvents WHERE status = 'ACTIVE' AND location_lat BETWEEN ? AND ? AND location_lng BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, lat - degLat);
            stmt.setDouble(2, lat + degLat);
            stmt.setDouble(3, lng - degLng);
            stmt.setDouble(4, lng + degLng);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Optional<CrisisEvent> findById(int eventId) {
        String sql = "SELECT * FROM CrisisEvents WHERE event_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public int countActiveInRegion(double lat, double lng, double radiusKm) {
        double degLat = radiusKm / 111.0;
        double degLng = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
        String sql = "SELECT COUNT(*) FROM CrisisEvents WHERE status = 'ACTIVE' AND location_lat BETWEEN ? AND ? AND location_lng BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, lat - degLat);
            stmt.setDouble(2, lat + degLat);
            stmt.setDouble(3, lng - degLng);
            stmt.setDouble(4, lng + degLng);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean create(CrisisEvent event) {
        String sql = "INSERT INTO CrisisEvents (event_type, severity, location_lat, location_lng, location_name, description, affected_radius_km, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, event.getEventType().name());
            stmt.setString(2, event.getSeverity().name());
            stmt.setDouble(3, event.getLocationLat());
            stmt.setDouble(4, event.getLocationLng());
            stmt.setString(5, event.getLocationName());
            stmt.setString(6, event.getDescription());
            stmt.setDouble(7, event.getAffectedRadiusKm());
            stmt.setString(8, event.getStatus() != null ? event.getStatus().name() : "ACTIVE");
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) event.setEventId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int eventId, CrisisEvent.Status status) {
        String sql = "UPDATE CrisisEvents SET status = ? WHERE event_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, eventId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private CrisisEvent mapResultSet(ResultSet rs) throws SQLException {
        CrisisEvent e = new CrisisEvent();
        e.setEventId(rs.getInt("event_id"));
        e.setEventType(CrisisEvent.EventType.valueOf(rs.getString("event_type")));
        e.setSeverity(CrisisEvent.Severity.valueOf(rs.getString("severity")));
        e.setLocationLat(rs.getDouble("location_lat"));
        e.setLocationLng(rs.getDouble("location_lng"));
        e.setLocationName(rs.getString("location_name"));
        e.setDescription(rs.getString("description"));
        e.setAffectedRadiusKm(rs.getDouble("affected_radius_km"));
        e.setStatus(CrisisEvent.Status.valueOf(rs.getString("status")));
        Timestamp t = rs.getTimestamp("reported_at");
        e.setReportedAt(t != null ? t.toLocalDateTime() : null);
        t = rs.getTimestamp("resolved_at");
        e.setResolvedAt(t != null ? t.toLocalDateTime() : null);
        return e;
    }
}
