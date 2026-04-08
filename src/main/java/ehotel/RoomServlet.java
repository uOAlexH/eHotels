package ehotel;

// For handling HTTP requests
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// For writing SQL commands
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class RoomServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Room table.

    It allows us to:
    1. View rooms, optionally filtering by hotel
    2. Create new rooms and modify existing ones
    3. Delete existing rooms

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles retrieving rooms

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Get requested action. If action=delete, we delete the room.
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteRoom(request, response, out);
            return;
        }

        // get the hotel ID from the request (may be null if user chose "All")
        String hotelId = request.getParameter("hotelId");

        // SQL CODE:
        // Selects rooms from hotel and joins to hotel for more info
        String sql = "SELECT r.*, h.name AS hotel_name FROM Room r "
                + "JOIN Hotel h ON r.hotel_id = h.hotel_id "
                + (hotelId != null ? "WHERE r.hotel_id = ? " : "")
                + "ORDER BY r.hotel_id, r.room_number";

        // try to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (hotelId != null) {
                ps.setInt(1, Integer.parseInt(hotelId));
            }
            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                json.append("{");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"roomNumber\":").append(rs.getInt("room_number")).append(",");
                json.append("\"price\":").append(rs.getDouble("price")).append(",");
                json.append("\"capacity\":").append(rs.getInt("capacity")).append(",");
                json.append("\"seaView\":").append(rs.getBoolean("sea_view")).append(",");
                json.append("\"mountainView\":").append(rs.getBoolean("mountain_view")).append(",");
                json.append("\"extendable\":").append(rs.getBoolean("extendable")).append(",");
                json.append("\"problemNotes\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("problem_notes"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles adding new rooms

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // If action=update, do that instead
        String action = request.getParameter("action");
        if ("update".equals(action)) {
            updateRoom(request, response, out);
            return;
        }

        // SQL CODE:
        // Just a common insertion
        String sql = "INSERT INTO Room (hotel_id, room_number, price, capacity, "
                + "sea_view, mountain_view, extendable, problem_notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("hotelId")));
            ps.setInt(2, Integer.parseInt(request.getParameter("roomNumber")));
            ps.setDouble(3, Double.parseDouble(request.getParameter("price")));
            ps.setInt(4, Integer.parseInt(request.getParameter("capacity")));
            ps.setBoolean(5, Boolean.parseBoolean(request.getParameter("seaView")));
            ps.setBoolean(6, Boolean.parseBoolean(request.getParameter("mountainView")));
            ps.setBoolean(7, Boolean.parseBoolean(request.getParameter("extendable")));

            String problemNotes = request.getParameter("problemNotes");
            if (problemNotes != null && !problemNotes.isEmpty()) {
                ps.setString(8, problemNotes);
            } else {
                ps.setNull(8, Types.VARCHAR);
            }

            ps.executeUpdate();
            out.print("{\"success\":true}");

        } catch (Exception e) { // can't connect
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // updates room
    private void updateRoom(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String sql = "UPDATE Room SET price=?, capacity=?, sea_view=?, mountain_view=?, "
                + "extendable=?, problem_notes=? "
                + "WHERE hotel_id=? AND room_number=?";

        // try to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setDouble(1, Double.parseDouble(request.getParameter("price")));
            ps.setInt(2, Integer.parseInt(request.getParameter("capacity")));
            ps.setBoolean(3, Boolean.parseBoolean(request.getParameter("seaView")));
            ps.setBoolean(4, Boolean.parseBoolean(request.getParameter("mountainView")));
            ps.setBoolean(5, Boolean.parseBoolean(request.getParameter("extendable")));

            String problemNotes = request.getParameter("problemNotes");
            if (problemNotes != null && !problemNotes.isEmpty()) {
                ps.setString(6, problemNotes);
            } else {
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setInt(7, Integer.parseInt(request.getParameter("hotelId")));
            ps.setInt(8, Integer.parseInt(request.getParameter("roomNumber")));

            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) { // can't connect
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // deletes an existing room
    private void deleteRoom(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        // just a simple delete query
        String sql = "DELETE FROM Room WHERE hotel_id = ? AND room_number = ?";

        // tries to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("hotelId")));
            ps.setInt(2, Integer.parseInt(request.getParameter("roomNumber")));
            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) { // can't connect
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }
}