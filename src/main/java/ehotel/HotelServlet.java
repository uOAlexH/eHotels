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

public class HotelServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Hotel table.

    It allows us to:
    1. View hotels, optionally filtering by city
    2. Create new hotels
    3. Delete existing hotels

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */


    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles retrieving hotels

        // plumbing
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Get requested action. If action=delete, we delete the hotel.
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteHotel(request, response, out);
            return;
        }

        // Get "city" from the request (may be null) so that we can filter by it
        String city = request.getParameter("city");

        // SQL CODE:
        // We select hotels, then join with HotelChain and Employee to display extra info
        // (very similar to query 4 in QueriesIndexesViews.sql, just with fewer attributes)
        String sql = "SELECT h.*, hc.name AS chain_name, e.full_name AS manager_name "
                + "FROM Hotel h "
                + "JOIN HotelChain hc ON h.chain_id = hc.chain_id "
                + "LEFT JOIN Employee e ON h.manager_id = e.employee_id "
                + (city != null && !city.isEmpty() ? "WHERE h.city = ? " : "");

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (city != null && !city.isEmpty()) {
                ps.setString(1, city);
            }
            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                json.append("{");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"chainId\":").append(rs.getInt("chain_id")).append(",");
                json.append("\"chainName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("chain_name"))).append("\",");
                json.append("\"name\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("name"))).append("\",");
                json.append("\"streetAddress\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("street_address"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"state\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("state"))).append("\",");
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\",");
                json.append("\"category\":").append(rs.getInt("category")).append(",");
                int managerId = rs.getInt("manager_id");
                json.append("\"managerId\":").append(rs.wasNull() ? "null" : managerId).append(",");
                json.append("\"managerName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("manager_name"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // can't connect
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
        // handles adding new hotels

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // SQL CODE:
        // Just inserting into the table and returning the generated id
        String sql = "INSERT INTO Hotel (chain_id, name, street_address, city, state, country, category) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING hotel_id";

        // try to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("chainId")));
            ps.setString(2, request.getParameter("name"));
            ps.setString(3, request.getParameter("streetAddress"));
            ps.setString(4, request.getParameter("city"));
            ps.setString(5, request.getParameter("state"));
            ps.setString(6, request.getParameter("country"));
            ps.setInt(7, Integer.parseInt(request.getParameter("category")));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"hotelId\":" + rs.getInt("hotel_id") + "}");
            }

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }


    // deletes hotel from DB
    private void deleteHotel(HttpServletRequest request, HttpServletResponse response, PrintWriter out)  throws IOException {

        String sql = "DELETE FROM Hotel WHERE hotel_id = ?"; // just delete by id

        // tries to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("id")));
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