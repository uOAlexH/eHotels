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

public class PaymentServlet extends HttpServlet {

    /*
    This servlet class handles actions related to making payments
    A payment is essentially just a special kind of update for rentings, where a certain amount
    of the Charges field is deduced.

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a POST request.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String rentingId = request.getParameter("rentingId");
        String amount = request.getParameter("amount");

        // SQL:
        // Reduces outstanding_charges by given amount, clamped at 0 (no negative balance)
        String sql = "UPDATE Renting SET outstanding_charges = "
                + "GREATEST(outstanding_charges - ?, 0) "
                + "WHERE renting_id = ? "
                + "RETURNING outstanding_charges";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setDouble(1, Double.parseDouble(amount));
            ps.setInt(2, Integer.parseInt(rentingId));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.print("{\"success\":true,\"remainingCharges\":" + rs.getDouble("outstanding_charges") + "}");
            } else {
                response.setStatus(404);
                out.print("{\"error\":\"Renting not found.\"}");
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
}