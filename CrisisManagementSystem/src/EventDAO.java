import java.sql.*;
import java.util.*;

public class EventDAO {

    public static void createTable() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement();

            String sql = "CREATE TABLE IF NOT EXISTS events (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "type TEXT," +
                    "location TEXT," +
                    "severity INTEGER)";

            st.execute(sql);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addEvent(Event event) {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "INSERT INTO events(type, location, severity) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, event.getType());
            ps.setString(2, event.getLocation());
            ps.setInt(3, event.getSeverity());

            ps.executeUpdate();

            System.out.println("Event added to database!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> getEvents() {
        List<String> list = new ArrayList<>();

        try {
            Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM events");

            while (rs.next()) {
                String data = rs.getInt("id") + " | " +
                        rs.getString("type") + " | " +
                        rs.getString("location") + " | Severity: " +
                        rs.getInt("severity");

                list.add(data);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}