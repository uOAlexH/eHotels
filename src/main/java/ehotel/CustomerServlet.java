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

public class CustomerServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the Customer table.

    It allows us to:
    1. View customers,
    2. Create new customers.
    3. Delete and modify existing customers.

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles retrieveing customers

        // plumbling
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Get requested action. If action=delete, we delete the given customer
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteCustomer(request, response, out);
            return;
        }

        // SQL CODE:
        // literally just a single select.
        String sql = "SELECT * FROM Customer";

        // Tries to get a database connection
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();

            // Generates a preparedStatement from the sql code above so that we can execute it
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");

            boolean first = true;
            while (rs.next()) { // while the ResultSet has more lines
                if (!first) json.append(",");
                first = false;
                // customer ID, full name, street/city/state/country, registration date, id type
                json.append("{");
                json.append("\"customerId\":").append(rs.getInt("customer_id")).append(",");
                json.append("\"fullName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("full_name"))).append("\",");
                json.append("\"streetAddress\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("street_address"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"state\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("state"))).append("\",");
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\",");
                json.append("\"registrationDate\":\"").append(rs.getDate("registration_date")).append("\",");
                json.append("\"idType\":\"").append(rs.getString("id_type")).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) { // can't connect
            response.setStatus(500);  // 500 means internal system error (which is what this is)
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection in the end
            try { db.close();
            } catch (SQLException e) { }
        }
    }

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // handles adding new customers and modifying existing ones

        // plumbling
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Gets the action. If it's "update" then we will want to modify an existing Customer
        String action = request.getParameter("action");
        if ("update".equals(action)) {
            updateCustomer(request, response, out);
            return;
        }

        // SQL:
        // Insert into customer and return the generated ID
        String sql = "INSERT INTO Customer (full_name, street_address, city, state, country, registration_date, id_type) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?::id_type) " // ? are parameter placeholders
                + "RETURNING customer_id";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, request.getParameter("fullName"));
            ps.setString(2, request.getParameter("streetAddress"));
            ps.setString(3, request.getParameter("city"));
            ps.setString(4, request.getParameter("state"));
            ps.setString(5, request.getParameter("country"));
            ps.setString(6, request.getParameter("idType"));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"customerId\":" + rs.getInt("customer_id") + "}");
            }

        } catch (Exception e) { // can't connect
            response.setStatus(500); // internal error
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // Update an existing customer
    private void updateCustomer(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        // can change any field BUT customer_id (since that's how we identify them)
        String sql = "UPDATE Customer SET full_name=?, street_address=?, city=?, "
                + "state=?, country=?, id_type=?::id_type WHERE customer_id=?";

        // try to connect
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, request.getParameter("fullName"));
            ps.setString(2, request.getParameter("streetAddress"));
            ps.setString(3, request.getParameter("city"));
            ps.setString(4, request.getParameter("state"));
            ps.setString(5, request.getParameter("country"));
            ps.setString(6, request.getParameter("idType"));
            ps.setInt(7, Integer.parseInt(request.getParameter("customerId")));

            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // deletes an existing customer
    private void deleteCustomer(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws IOException {

        String sql = "DELETE FROM Customer WHERE customer_id = ?";

        // tries to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(request.getParameter("id")));
            int rows = ps.executeUpdate();
            out.print("{\"success\":" + (rows > 0) + "}");

        } catch (Exception e) {
            response.setStatus(500);
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally { // close the connection
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }
}
