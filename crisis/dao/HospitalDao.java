package com.crisis.dao;

import com.crisis.model.Hospital;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Hospital entity.
 */
public class HospitalDao {

    public List<Hospital> findAll() {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT * FROM Hospitals ORDER BY status, beds_available DESC";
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

    public List<Hospital> findNearby(double lat, double lng, int limit) {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT *, (6371 * acos(cos(radians(?)) * cos(radians(location_lat)) * cos(radians(location_lng) - radians(?)) + sin(radians(?)) * sin(radians(location_lat)))) AS distance " +
                "FROM Hospitals WHERE status != 'CLOSED' ORDER BY distance LIMIT ?";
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

    private Hospital mapResultSet(ResultSet rs) throws SQLException {
        Hospital h = new Hospital();
        h.setHospitalId(rs.getInt("hospital_id"));
        h.setName(rs.getString("name"));
        h.setLocationLat(rs.getDouble("location_lat"));
        h.setLocationLng(rs.getDouble("location_lng"));
        h.setAddress(rs.getString("address"));
        h.setContactPhone(rs.getString("contact_phone"));
        h.setEmergencyLine(rs.getString("emergency_line"));
        h.setBedsAvailable(rs.getInt("beds_available"));
        h.setStatus(Hospital.Status.valueOf(rs.getString("status")));
        return h;
    }
}
