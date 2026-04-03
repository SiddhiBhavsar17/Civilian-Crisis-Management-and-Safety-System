package com.crisis.dao;

import com.crisis.model.Message;
import com.crisis.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Message entity (Emergency Communication).
 */
public class MessageDao {

    public List<Message> findBySenderId(int senderId) {
        List<Message> list = new ArrayList<>();
        String sql = "SELECT * FROM Messages WHERE sender_id = ? ORDER BY sent_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, senderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean create(Message msg) {
        String sql = "INSERT INTO Messages (sender_id, message_type, content, recipient_contact_id, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, msg.getSenderId());
            stmt.setString(2, msg.getMessageType().name());
            stmt.setString(3, msg.getContent());
            stmt.setObject(4, msg.getRecipientContactId());
            stmt.setString(5, msg.getStatus() != null ? msg.getStatus().name() : "SENT");
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) msg.setMessageId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Message mapResultSet(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setMessageId(rs.getInt("message_id"));
        m.setSenderId(rs.getInt("sender_id"));
        m.setMessageType(Message.MessageType.valueOf(rs.getString("message_type")));
        m.setContent(rs.getString("content"));
        int rci = rs.getInt("recipient_contact_id");
        m.setRecipientContactId(rs.wasNull() ? null : rci);
        m.setStatus(Message.Status.valueOf(rs.getString("status")));
        Timestamp t = rs.getTimestamp("sent_at");
        m.setSentAt(t != null ? t.toLocalDateTime() : null);
        return m;
    }
}
