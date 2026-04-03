package com.crisis.dao;

import com.crisis.model.FoodSupplyCenter;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for FoodSupplyCenter entity.
 */
public class FoodSupplyCenterDao {

    public List<FoodSupplyCenter> findAll() {
        List<FoodSupplyCenter> list = new ArrayList<>();
        String sql = "SELECT * FROM FoodSupplyCenters WHERE status != 'CLOSED'";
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

    public List<FoodSupplyCenter> findNearby(double lat, double lng, int limit) {
        List<FoodSupplyCenter> list = new ArrayList<>();
        String sql = "SELECT *, (6371 * acos(cos(radians(?)) * cos(radians(location_lat)) * cos(radians(location_lng) - radians(?)) + sin(radians(?)) * sin(radians(location_lat)))) AS distance " +
                "FROM FoodSupplyCenters WHERE status = 'OPEN' OR status = 'LIMITED' ORDER BY distance LIMIT ?";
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

    private FoodSupplyCenter mapResultSet(ResultSet rs) throws SQLException {
        FoodSupplyCenter c = new FoodSupplyCenter();
        c.setCenterId(rs.getInt("center_id"));
        c.setName(rs.getString("name"));
        c.setLocationLat(rs.getDouble("location_lat"));
        c.setLocationLng(rs.getDouble("location_lng"));
        c.setAddress(rs.getString("address"));
        c.setContactPhone(rs.getString("contact_phone"));
        c.setSuppliesAvailable(rs.getBoolean("supplies_available"));
        c.setOperatingHours(rs.getString("operating_hours"));
        c.setStatus(FoodSupplyCenter.Status.valueOf(rs.getString("status")));
        return c;
    }
}
