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

public class BookingServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Booking table.

    It allows us to:
    1. View bookings (optionally filtering by customer ID),
    2. Create new bookings
    3. Delete existing bookings (adhering to the archival requirements when we do)

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles retrieving the bookings

        // plumbling
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Get requested action. If action=delete, we delete the booking.
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteBooking(request, response, out);
            return;
        }

        // Get customerID from the request (may be null) so that we can filter by customer
        String customerId = request.getParameter("customerId");

        // SQL CODE:
        // We select bookings, then left-join with hotel and customer to display extra info
        // (very similar to query 4 in QueriesIndexesViews.sql, just with fewer attributes)
        String sql = "SELECT b.*, h.name AS hotel_name, c.full_name AS customer_name FROM Booking b "
                + "LEFT JOIN Hotel h ON b.hotel_id = h.hotel_id "
                + "LEFT JOIN Customer c ON b.customer_id = c.customer_id "
                + (customerId != null ? "WHERE b.customer_id = ? " : "") // if customer ID is not null, we want to filter by it
                + "ORDER BY b.booking_date ASC";

        // Tries to get a new database connection
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();

            // Generates a preparedStatement from the sql code above so that we can execute it
            PreparedStatement ps = conn.prepareStatement(sql);
            if (customerId != null) {
                ps.setInt(1, Integer.parseInt(customerId));
            }
            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) { // while the ResultSet has more lines
                if (!first) json.append(",");
                first = false;
                // booking ID, customer ID, customer name, Hotel ID, Hotel Name, Room number, start/end date, booking status
                json.append("{");
                json.append("\"bookingId\":").append(rs.getInt("booking_id")).append(",");
                json.append("\"customerId\":").append(rs.getInt("customer_id")).append(",");
                json.append("\"customerName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("customer_name"))).append("\",");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"roomNumber\":").append(rs.getInt("room_number")).append(",");
                json.append("\"startDate\":\"").append(rs.getDate("start_date")).append("\",");
                json.append("\"endDate\":\"").append(rs.getDate("end_date")).append("\",");
                json.append("\"bookingDate\":\"").append(rs.getDate("booking_date")).append("\",");
                json.append("\"bookingStatus\":\"").append(rs.getString("booking_status")).append("\"");
                json.append("}");
            }
            json.append("]");
            out.print(json.toString());

        } catch (Exception e) {
            // 500 means internal system error (which is what this is)
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            // close the database
            try { db.close();
            } catch (SQLException e) { }
        }
    }

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles adding new booking

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // get parameters from fields
        String customerId = request.getParameter("customerId");
        String hotelId = request.getParameter("hotelId");
        String roomNumber = request.getParameter("roomNumber");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        // SQL CODE:
        // adds a new row into the Booking table using parameter placeholders and today's date for booking date
        // then returns the booking_id of the newly inserted row
        String sql = "INSERT INTO Booking (customer_id, hotel_id, room_number, start_date, end_date, booking_date, booking_status) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, 'active') " // ? are parameter placeholders
                + "RETURNING booking_id";

        // Tries to get a new database connection
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            // sets parameters to specific ints (just counts up from 1)
            ps.setInt(1, Integer.parseInt(customerId));
            ps.setInt(2, Integer.parseInt(hotelId));
            ps.setInt(3, Integer.parseInt(roomNumber));
            ps.setDate(4, Date.valueOf(startDate));
            ps.setDate(5, Date.valueOf(endDate));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"bookingId\":" + rs.getInt("booking_id") + "}");
            }

        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            try { db.close();
            } catch (SQLException e) { }
        }
    }

    // Deletes a given booking from the db
    // Remark: this will fire trigger 5 in 2_eHotels_Define_Triggers.sql, creating a BookingArchive with the same info
    private void deleteBooking(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String id = request.getParameter("id");
        String sql = "DELETE FROM Booking WHERE booking_id = ?";

        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(id));
            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            try { db.close();
            } catch (SQLException e) { }
        }
    }
}