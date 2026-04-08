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

public class EmployeeServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Employee table.

    It allows us to:
    1. View employees,
    2. Create new (hire) employees.
    3. Delete and modify existing employees.

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles retrieving employees

        // plumbling
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Get requested action. If action=delete, we delete the given employee
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteEmployee(request, response, out);
            return;
        }

        // Gets the hotel ID associated with the query.
        // May be blank if no filters were provided
        String hotelId = request.getParameter("hotelId");

        // SQL CODE:
        // Selects employees and joins with hotel for more info.
        // Enables optional filter by hotel id
        String sql = "SELECT e.*, h.name AS hotel_name FROM Employee e "
                + "JOIN Hotel h ON e.hotel_id = h.hotel_id "
                + (hotelId != null ? "WHERE e.hotel_id = ? " : "");

        // Tries to get a database connection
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
                json.append("\"employeeId\":").append(rs.getInt("employee_id")).append(",");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"fullName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("full_name"))).append("\",");
                json.append("\"streetAddress\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("street_address"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"state\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("state"))).append("\",");
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\",");
                json.append("\"ssnSin\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("ssn_sin"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // can't connect
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection in the end
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles adding new employees and modifying existing ones

        // plumbling
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Gets the action. If it's "update" then we will want to modify an existing Customer
        String action = request.getParameter("action");
        if ("update".equals(action)) {
            updateEmployee(request, response, out);
            return;
        }

        // SQL:
        // Insert into Employee and return the generated ID
        String sql = "INSERT INTO Employee (hotel_id, full_name, street_address, city, state, country, ssn_sin) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)"  // ? are parameter placeholders
                + "RETURNING employee_id";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("hotelId")));
            ps.setString(2, request.getParameter("fullName"));
            ps.setString(3, request.getParameter("streetAddress"));
            ps.setString(4, request.getParameter("city"));
            ps.setString(5, request.getParameter("state"));
            ps.setString(6, request.getParameter("country"));
            ps.setString(7, request.getParameter("ssnSin"));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"employeeId\":" + rs.getInt("employee_id") + "}");
            }

        } catch (Exception e) { // can't connect
            response.setStatus(500); // internal error
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // updates the attributes of an existing employee
    private void updateEmployee(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        // can change any field BUT customer_id (since that's how we identify them)
        String sql = "UPDATE Employee SET hotel_id=?, full_name=?, street_address=?, "
                + "city=?, state=?, country=?, ssn_sin=? WHERE employee_id=?";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("hotelId")));
            ps.setString(2, request.getParameter("fullName"));
            ps.setString(3, request.getParameter("streetAddress"));
            ps.setString(4, request.getParameter("city"));
            ps.setString(5, request.getParameter("state"));
            ps.setString(6, request.getParameter("country"));
            ps.setString(7, request.getParameter("ssnSin"));
            ps.setInt(8, Integer.parseInt(request.getParameter("employeeId")));

            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close db
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // deletes an existing employee
    private void deleteEmployee(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String sql = "DELETE FROM Employee WHERE employee_id = ?";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("id")));
            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) { // connection failed
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close db
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }
}
