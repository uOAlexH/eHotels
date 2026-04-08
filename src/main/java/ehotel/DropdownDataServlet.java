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

public class DropdownDataServlet extends HttpServlet {

    /*
    This servlet class handles actions related to drop down menus in the application.

    The application uses drop down menus for cities, hotels and (hotel)chains, corresponding to the methods
    queryCities, queryHotels and queryChains in this file. Those methods just collect every city, hotel
    or chain in the DB respectively.

    */


    @Override // Called by the server (via the service method) to allow a servlet to handle a GET request.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // plumbing
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String type = request.getParameter("type");

        // THREE TYPES OF DROPDOWN MENUS IN THE APPLICATION:
        // cities, chains and hotels
        switch (type != null ? type : "") {
            case "cities":
                queryCities(out, response);
                break;
            case "chains":
                queryChains(out, response);
                break;
            case "hotels":
                queryHotels(out, response);
                break;
            default:
                response.setStatus(400);
                out.print("{\"error\":\"Invalid type. Use 'cities', 'chains', or 'hotels'.\"}");
        }
    }

    // Gets every distinct city in the DB
    private void queryCities(PrintWriter out, HttpServletResponse response) throws IOException {
        String sql = "SELECT DISTINCT city, state, country FROM Hotel "
                    + "ORDER BY country, state, city"; // country then state/province then city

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
                json.append("\"country\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("country"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) {
            response.setStatus(500); // 500 is internal server error
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            try {
                db.close();
            } catch (SQLException e) {}
        }
    }

    // Gets every distinct hotel in the db, and joins with chain for some additional information
    private void queryHotels(PrintWriter out, HttpServletResponse response) throws IOException {
        String sql = "SELECT h.hotel_id, h.name, h.city, hc.name AS chain_name "
                + "FROM Hotel h JOIN HotelChain hc ON h.chain_id = hc.chain_id "
                + "ORDER BY hc.name, h.name"; // chain name, then hotel name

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
                json.append("\"name\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("name"))).append("\",");
                json.append("\"city\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("city"))).append("\",");
                json.append("\"chainName\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("chain_name"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) {
            response.setStatus(500); // 500 is internal server error
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            try {
                db.close();
            } catch (SQLException e) { }
        }
    }

    // Gets every distinct hotel chain in the db
    private void queryChains(PrintWriter out, HttpServletResponse response) throws IOException {
        String sql = "SELECT chain_id, name FROM HotelChain ORDER BY name"; // order by name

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
                json.append("\"chainId\":").append(rs.getInt("chain_id")).append(",");
                json.append("\"name\":\"").append(EscapeJSONHelper.escapeJson(rs.getString("name"))).append("\"");
                json.append("}");
            }

            json.append("]");
            out.print(json.toString());

        } catch (Exception e) {
            response.setStatus(500); // 500 is internal server error
            out.print("{\"error\":\"" + EscapeJSONHelper.escapeJson(e.getMessage()) + "\"}");
        } finally {
            try {
                db.close();
            } catch (SQLException e) { }
        }
    }

}