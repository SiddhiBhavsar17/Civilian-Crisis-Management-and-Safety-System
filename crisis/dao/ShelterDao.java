package com.crisis.dao;

import com.crisis.model.Shelter;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Shelter entity.
 */
public class ShelterDao {

    public List<Shelter> findAll() {
        List<Shelter> list = new ArrayList<>();
        String sql = "SELECT * FROM Shelters ORDER BY status, current_occupancy";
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

    public List<Shelter> findAvailable() {
        List<Shelter> list = new ArrayList<>();
        String sql = "SELECT * FROM Shelters WHERE status = 'AVAILABLE' AND current_occupancy < capacity ORDER BY current_occupancy";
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

    public List<Shelter> findNearby(double lat, double lng, int limit) {
        List<Shelter> list = new ArrayList<>();
        // Haversine approximation - ordered by distance
        String sql = "SELECT *, (6371 * acos(cos(radians(?)) * cos(radians(location_lat)) * cos(radians(location_lng) - radians(?)) + sin(radians(?)) * sin(radians(location_lat)))) AS distance " +
                "FROM Shelters WHERE status != 'CLOSED' ORDER BY distance LIMIT ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, lat);
            stmt.setDouble(2, lng);
            stmt.setDouble(3, lat);
            stmt.setInt(4, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Shelter> findFull() {
        List<Shelter> list = new ArrayList<>();
        String sql = "SELECT * FROM Shelters WHERE status = 'FULL' OR current_occupancy >= capacity";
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

    public boolean updateOccupancy(int shelterId, int occupancy) {
        String sql = "UPDATE Shelters SET current_occupancy = ?, status = CASE WHEN ? >= capacity THEN 'FULL' ELSE 'AVAILABLE' END, updated_at = NOW() WHERE shelter_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, occupancy);
            stmt.setInt(2, occupancy);
            stmt.setInt(3, shelterId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Shelter mapResultSet(ResultSet rs) throws SQLException {
        Shelter s = new Shelter();
        s.setShelterId(rs.getInt("shelter_id"));
        s.setName(rs.getString("name"));
        s.setLocationLat(rs.getDouble("location_lat"));
        s.setLocationLng(rs.getDouble("location_lng"));
        s.setAddress(rs.getString("address"));
        s.setCapacity(rs.getInt("capacity"));
        s.setCurrentOccupancy(rs.getInt("current_occupancy"));
        s.setContactPhone(rs.getString("contact_phone"));
        s.setContactEmail(rs.getString("contact_email"));
        s.setStatus(Shelter.Status.valueOf(rs.getString("status")));
        return s;
    }
}
