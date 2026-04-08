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

public class SearchRoomsServlet extends HttpServlet {

    /*
    This servlet class handles the main Search functionality of the project:
    Searching for available rooms given several critera, such as dates, locations, categories, etc.

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // plumbing
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // getting parameters for SQL command
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String city = request.getParameter("city");
        String chainId = request.getParameter("chainId");
        String category = request.getParameter("category");
        String capacity = request.getParameter("capacity");
        String maxPrice = request.getParameter("maxPrice");
        String minRooms = request.getParameter("minRooms");


        // Uses StringBuilder to construct large SQL command
        // strongly based on Query 3 given in the file 4_eHotels_QueriesIndexesViews.sql

        // This part of the query  always runs regardless of filters.
        // It selects room details, hotel details and chain details by joining the three tables together.
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.hotel_id, r.room_number, r.price, r.capacity, r.sea_view, r.mountain_view, r.extendable, r.problem_notes, ");
        sql.append("h.name AS hotel_name, h.city, h.state, h.country, h.category, hc.name AS chain_name, hc.chain_id ");
        sql.append("FROM Room r ");
        sql.append("JOIN Hotel h ON r.hotel_id = h.hotel_id ");
        sql.append("JOIN HotelChain hc ON h.chain_id = hc.chain_id ");
        // These two commands are only really necessary if the user entered a value for minRooms, but it still works with them
        sql.append("JOIN (SELECT hotel_id, COUNT(*) AS room_count FROM Room ");
        sql.append("GROUP BY hotel_id) rc ON h.hotel_id = rc.hotel_id ");


        // Trick I learned from stackoverflow:
        // Allows every filter condition can start with 'AND' without worrying about whether it's the first condition or not.
        // Otherwise, we'd need to know where the first condition was to put the 'WHERE', but that's hard because of all the if statements
        sql.append("WHERE 1=1 ");

        // If a start and end date were defined, check for overlap
        if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            sql.append("AND NOT EXISTS (SELECT 1 FROM Booking b ");
            sql.append("WHERE b.hotel_id = r.hotel_id AND b.room_number = r.room_number ");
            sql.append("AND b.booking_status = 'active' ");
            sql.append("AND b.start_date < ? AND ? < b.end_date) ");

            sql.append("AND NOT EXISTS (SELECT 1 FROM Renting rt ");
            sql.append("WHERE rt.hotel_id = r.hotel_id AND rt.room_number = r.room_number ");
            sql.append("AND rt.start_date < ? AND ? < rt.end_date) ");
        }

        // If a city was given, check that it matches
        if (city != null && !city.isEmpty()) {
            sql.append("AND h.city = ? ");
        }

        // If a chain ID was given, check that it matches
        if (chainId != null && !chainId.isEmpty()) {
            sql.append("AND hc.chain_id = ? ");
        }

        // if a category (num stars) was given, check that it is AT LEAST that much
        // (that's the standard behaviour of star-filters like that in real apps)
        if (category != null && !category.isEmpty()) {
            sql.append("AND h.category >= ? ");
        }
        // if capacity was given, check that it is AT LEAST that much
        if (capacity != null && !capacity.isEmpty()) {
            sql.append("AND r.capacity >= ? ");
        }
        // if maxPrice was given, check that it is AT MOST that much
        if (maxPrice != null && !maxPrice.isEmpty()) {
            sql.append("AND r.price <= ? ");
        }
        // if minRooms was given, check that it is AT LEAST that much
        if (minRooms != null && !minRooms.isEmpty()) {
            sql.append("AND rc.room_count >= ? ");
        }

        // (SQL query complete)


        // try to connect to DB
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();

            // run it
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int paramIndex = 1;

            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                ps.setDate(paramIndex++, Date.valueOf(endDate));
                ps.setDate(paramIndex++, Date.valueOf(startDate));
                ps.setDate(paramIndex++, Date.valueOf(endDate));
                ps.setDate(paramIndex++, Date.valueOf(startDate));
            }
            if (city != null && !city.isEmpty()) {
                ps.setString(paramIndex++, city);
            }
            if (chainId != null && !chainId.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(chainId));
            }
            if (category != null && !category.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(category));
            }
            if (capacity != null && !capacity.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(capacity));
            }
            if (maxPrice != null && !maxPrice.isEmpty()) {
                ps.setDouble(paramIndex++, Double.parseDouble(maxPrice));
            }
            if (minRooms != null && !minRooms.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(minRooms));
            }

            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;

                json.append("{");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"roomNumber\":").append(rs.getInt("room_number")).append(",");
                json.append("\"price\":").append(rs.getDouble("price")).append(",");
                json.append("\"capacity\":").append(rs.getInt("capacity")).append(",");
                json.append("\"seaView\":").append(rs.getBoolean("sea_view")).append(",");
                json.append("\"mountainView\":").append(rs.getBoolean("mountain_view")).append(",");
                json.append("\"extendable\":").append(rs.getBoolean("extendable")).append(",");
                json.append("\"problemNotes\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("problem_notes"))).append("\",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"state\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("state"))).append("\",");
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\",");
                json.append("\"category\":").append(rs.getInt("category")).append(",");
                json.append("\"chainName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("chain_name"))).append("\",");
                json.append("\"chainId\":").append(rs.getInt("chain_id"));
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // Connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {

            }
        }
    }
}