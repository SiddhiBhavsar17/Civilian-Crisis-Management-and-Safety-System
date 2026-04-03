package com.crisis.dao;

import com.crisis.model.EmergencyContact;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for EmergencyContact entity.
 */
public class EmergencyContactDao {

    public List<EmergencyContact> findByUserId(int userId) {
        List<EmergencyContact> list = new ArrayList<>();
        String sql = "SELECT * FROM EmergencyContacts WHERE user_id = ? ORDER BY is_primary DESC, contact_name";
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

    public boolean create(EmergencyContact contact) {
        String sql = "INSERT INTO EmergencyContacts (user_id, contact_name, phone, email, relationship, is_primary) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, contact.getUserId());
            stmt.setString(2, contact.getContactName());
            stmt.setString(3, contact.getPhone());
            stmt.setString(4, contact.getEmail());
            stmt.setString(5, contact.getRelationship());
            stmt.setBoolean(6, contact.isPrimary());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) contact.setContactId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int contactId) {
        String sql = "DELETE FROM EmergencyContacts WHERE contact_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contactId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private EmergencyContact mapResultSet(ResultSet rs) throws SQLException {
        EmergencyContact c = new EmergencyContact();
        c.setContactId(rs.getInt("contact_id"));
        c.setUserId(rs.getInt("user_id"));
        c.setContactName(rs.getString("contact_name"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setRelationship(rs.getString("relationship"));
        c.setPrimary(rs.getBoolean("is_primary"));
        return c;
    }
}
