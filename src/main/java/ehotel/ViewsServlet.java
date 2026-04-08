package ehotel;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class ViewsServlet extends HttpServlet {

    /*
    This servlet class handles actions related to the database Views
    Implemented in part 2f

    The two views are:
    View 1: the first view is the number of available rooms per area
    View 2: the second view is the aggregated capacity of all the rooms of a specific hotel.

    Like every servlet in this project, much of the methods are overwritten from jakarta.servlet.http.HttpServlet which
    "is an abstract class to be subclassed to create an HTTP servlet suitable for a Web site."
    (from https://jakarta.ee/specifications/platform/9/apidocs/jakarta/servlet/http/httpservlet)
    */

    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String view = request.getParameter("view");
        if ("available_rooms".equals(view)) {
            queryAvailableRooms(out, response);
        } else if ("hotel_capacity".equals(view)) {
            queryHotelCapacity(out, response);
        } else {
            response.setStatus(500);
            out.print("{\"error\":\"Invalid view. Use 'available_rooms' or 'hotel_capacity'.\"}");
        }
    }


    // VIEW 1: AVAILABLE ROOMS PER AREA
    // Remark: I interpreted 'area' as meaning a city.
    private void queryAvailableRooms(PrintWriter out, HttpServletResponse response) throws IOException {

        // SQL CODE:
        // Uses view 1 from 4_eHotels_QueriesIndexesViews.sql
        String sql = "SELECT * FROM available_rooms_per_area";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                json.append("{");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"state\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("state"))).append("\",");
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\",");
                json.append("\"availableRooms\":").append(rs.getInt("available_rooms"));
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


    // VIEW 2: TOTAL CAPACITY PER HOTEL
    private void queryHotelCapacity(PrintWriter out, HttpServletResponse response) throws IOException {

        // SQL CODE:
        // Uses view 2 from 4_eHotels_QueriesIndexesViews.sql
        String sql = "SELECT * FROM aggregated_capacity_per_hotel";

        // try to connect to db
        DBConnection db = new DBConnection();
        try {
            Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                json.append("{");
                json.append("\"hotelId\":").append(rs.getInt("hotel_id")).append(",");
                json.append("\"hotelName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("hotel_name"))).append("\",");
                json.append("\"chainName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("chain_name"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"category\":").append(rs.getInt("category")).append(",");
                json.append("\"totalRooms\":").append(rs.getInt("total_rooms")).append(",");
                json.append("\"totalCapacity\":").append(rs.getInt("total_capacity"));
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
            } catch (SQLException e) { }
        }
    }
}