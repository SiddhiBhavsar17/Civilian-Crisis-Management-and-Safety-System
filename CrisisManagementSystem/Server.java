import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.sql.*;

public class Server {

    // DB CONNECTION + AUTO TABLE CREATE
    static Connection getConnection() throws Exception {
        Class.forName("org.sqlite.JDBC");
        Connection con = DriverManager.getConnection("jdbc:sqlite:crisis.db");

        Statement stmt = con.createStatement();

        stmt.execute("CREATE TABLE IF NOT EXISTS events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "type TEXT," +
                "location TEXT," +
                "severity INTEGER)");

        stmt.execute("CREATE TABLE IF NOT EXISTS contacts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "phone TEXT)");

        stmt.execute("CREATE TABLE IF NOT EXISTS resources (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "location TEXT," +
                "type TEXT)");

        return con;
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(5000), 0);

        System.out.println("🔥 Server running at http://localhost:5000");

        server.createContext("/", exchange -> {

            // ✅ CORS HEADERS (VERY IMPORTANT)
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            // ✅ HANDLE PREFLIGHT (FIXES CORS ERRORS)
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                String request = new String(is.readAllBytes());

                String response = handleRequest(request);

                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } else {
                String response = "Server is running";
                exchange.sendResponseHeaders(200, response.length());
                exchange.getResponseBody().write(response.getBytes());
                exchange.close();
            }
        });

        server.start();
    }

    static String handleRequest(String req) {
        try {

            // ADD EVENT
            if (req.startsWith("ADD_EVENT")) {
                String[] d = req.split("\\|");

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO events(type, location, severity) VALUES (?, ?, ?)");
                    ps.setString(1, d[1]);
                    ps.setString(2, d[2]);
                    ps.setInt(3, Integer.parseInt(d[3]));
                    ps.executeUpdate();
                }

                return "Event Added";
            }

            // GET EVENTS (LATEST FIRST)
            if (req.equals("GET_EVENTS")) {
                StringBuilder res = new StringBuilder();

                try (Connection con = getConnection()) {
                    ResultSet rs = con.createStatement()
                        .executeQuery("SELECT * FROM events ORDER BY id DESC");

                    while (rs.next()) {
                        res.append(rs.getInt("id")).append(" | ")
                           .append(rs.getString("type")).append(" | ")
                           .append(rs.getString("location")).append(" | Severity: ")
                           .append(rs.getInt("severity")).append("\n");
                    }
                }

                return res.toString();
            }

            // ADD CONTACT
            if (req.startsWith("ADD_CONTACT")) {
                String[] d = req.split("\\|");

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO contacts(name, phone) VALUES (?, ?)");
                    ps.setString(1, d[1]);
                    ps.setString(2, d[2]);
                    ps.executeUpdate();
                }

                return "Contact Added";
            }

            // GET CONTACTS
            if (req.equals("GET_CONTACTS")) {
                StringBuilder res = new StringBuilder();

                try (Connection con = getConnection()) {
                    ResultSet rs = con.createStatement()
                        .executeQuery("SELECT * FROM contacts");

                    while (rs.next()) {
                        res.append(rs.getString("name"))
                           .append(" → ")
                           .append(rs.getString("phone"))
                           .append("\n");
                    }
                }

                return res.toString();
            }

            // ADD RESOURCE
            if (req.startsWith("ADD_RESOURCE")) {
                String[] d = req.split("\\|");

                try (Connection con = getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO resources(name, location, type) VALUES (?, ?, ?)");
                    ps.setString(1, d[1]);
                    ps.setString(2, d[2]);
                    ps.setString(3, d[3]);
                    ps.executeUpdate();
                }

                return "Resource Added";
            }

            // GET RESOURCES
            if (req.equals("GET_RESOURCES")) {
                StringBuilder res = new StringBuilder();

                try (Connection con = getConnection()) {
                    ResultSet rs = con.createStatement()
                        .executeQuery("SELECT * FROM resources");

                    while (rs.next()) {
                        res.append(rs.getString("name"))
                           .append(" | ")
                           .append(rs.getString("location"))
                           .append(" | ")
                           .append(rs.getString("type"))
                           .append("\n");
                    }
                }

                return res.toString();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }

        return "Invalid Request";
    }
}