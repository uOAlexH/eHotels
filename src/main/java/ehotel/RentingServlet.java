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

public class RentingServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Renting table.

    It allows us to:
    1. View rentings, optionally filtering by customer ID
    2. Create new rentings by "checking in" customers
        Checked-in customers can be from bookings or walk-ins

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)

     */


    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Optional customerID parameter for filtering
        String customerId = request.getParameter("customerId");

        // SQL CODE:
        // Simple select and joins
        String sql = "SELECT rt.*, h.name AS hotel_name, c.full_name AS customer_name, "
                + "e.full_name AS employee_name "
                + "FROM Renting rt "
                + "LEFT JOIN Hotel h ON rt.hotel_id = h.hotel_id "
                + "LEFT JOIN Customer c ON rt.customer_id = c.customer_id "
                + "LEFT JOIN Employee e ON rt.employee_id = e.employee_id "
                + (customerId != null && !customerId.isEmpty() ? "WHERE rt.customer_id = ? " : "")
                + "ORDER BY rt.start_date ASC";


        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (customerId != null && !customerId.isEmpty()) {
                ps.setInt(1, Integer.parseInt(customerId));
            }

            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                json.append("{");
                json.append("\"rentingId\":").append(rs.getInt("renting_id")).append(",");
                json.append("\"customerId\":").append(rs.getInt("customer_id")).append(",");
                json.append("\"customerName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("customer_name"))).append("\",");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"roomNumber\":").append(rs.getInt("room_number")).append(",");
                json.append("\"employeeId\":").append(rs.getInt("employee_id")).append(",");
                json.append("\"employeeName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("employee_name"))).append("\",");
                int bookingId = rs.getInt("booking_id");
                json.append("\"bookingId\":").append(rs.wasNull() ? "null" : bookingId).append(",");
                json.append("\"startDate\":\"").append(rs.getDate("start_date")).append("\",");
                json.append("\"endDate\":\"").append(rs.getDate("end_date")).append("\",");
                json.append("\"outstandingCharges\":").append(rs.getDouble("outstanding_charges")).append(",");
                json.append("\"rentingStatus\":\"").append(rs.getString("renting_status")).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Gets the associated action parameter
        String action = request.getParameter("action");
        // We have the following cases:
        if ("checkin".equals(action)) { // check-in (convert existing booking)
            doCheckIn(request, response, out);
        } else if ("walkin".equals(action)) { // walk-in (no prior booking)
            doWalkIn(request, response, out);
        } else if ("checkout".equals(action)) { // check-out
            doCheckOut(request, response, out);
        } else {
            response.setStatus(500);
            out.print("{\"error\":\"Invalid action. Use 'checkin', 'walkin', or 'checkout'.\"}");
        }
    }

    // create a Renting for an already-booked customer
    private void doCheckIn(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String bookingId = request.getParameter("bookingId");
        String employeeId = request.getParameter("employeeId");

        String fetchSql = "SELECT * FROM Booking WHERE booking_id = ? AND booking_status = 'active'";

        String insertSql = "INSERT INTO Renting (customer_id, hotel_id, room_number, "
                + "employee_id, booking_id, start_date, end_date, "
                + "outstanding_charges, renting_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 0.00, 'checkedIn') "
                + "RETURNING renting_id";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();

            PreparedStatement fetchPs = conn.prepareStatement(fetchSql);
            fetchPs.setInt(1, Integer.parseInt(bookingId));
            ResultSet rs = fetchPs.executeQuery();

            if (!rs.next()) {
                response.setStatus(404);
                out.print("{\"error\":\"Active booking not found.\"}");
                return;
            }

            int customerId = rs.getInt("customer_id");
            int hotelId = rs.getInt("hotel_id");
            int roomNumber = rs.getInt("room_number");
            Date startDate = rs.getDate("start_date");
            Date endDate = rs.getDate("end_date");

            PreparedStatement insertPs = conn.prepareStatement(insertSql);
            insertPs.setInt(1, customerId);
            insertPs.setInt(2, hotelId);
            insertPs.setInt(3, roomNumber);
            insertPs.setInt(4, Integer.parseInt(employeeId));
            insertPs.setInt(5, Integer.parseInt(bookingId));
            insertPs.setDate(6, startDate);
            insertPs.setDate(7, endDate);

            ResultSet insertRs = insertPs.executeQuery();
            if (insertRs.next()) {
                out.print("{\"success\":true,\"rentingId\":" + insertRs.getInt("renting_id") + "}");
            }

        } catch (Exception e) { // try to connnect
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // Create a Renting for a customer without a prior booking
    private void doWalkIn(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String customerId = request.getParameter("customerId");
        String hotelId = request.getParameter("hotelId");
        String roomNumber = request.getParameter("roomNumber");
        String employeeId = request.getParameter("employeeId");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        String sql = "INSERT INTO Renting (customer_id, hotel_id, room_number, "
                + "employee_id, booking_id, start_date, end_date, "
                + "outstanding_charges, renting_status) "
                + "VALUES (?, ?, ?, ?, NULL, ?, ?, 0.00, 'checkedIn') " // null booking id
                + "RETURNING renting_id";


        // try to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(customerId));
            ps.setInt(2, Integer.parseInt(hotelId));
            ps.setInt(3, Integer.parseInt(roomNumber));
            ps.setInt(4, Integer.parseInt(employeeId));
            ps.setDate(5, Date.valueOf(startDate));
            ps.setDate(6, Date.valueOf(endDate));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"rentingId\":" + rs.getInt("renting_id") + "}");
            }

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // Performs checkout (just a special kind of update)
    private void doCheckOut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String rentingId = request.getParameter("rentingId");
        String sql = "UPDATE Renting SET renting_status = 'checkedOut' WHERE renting_id = ?";

        // tries to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(rentingId));
            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }
}

