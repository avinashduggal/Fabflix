package movies;

import com.google.gson.JsonObject;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(name = "InsertStarServlet", urlPatterns = "/_dashboard/api/insertStar")
public class InsertStarServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/masterdb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        JsonObject result = new JsonObject();
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession();
        if (session.getAttribute("employee") == null) {
            result.addProperty("status", "fail");
            result.addProperty("message", "Authentication required");
            out.write(result.toString());
            return;
        }

        try {
            String starName = request.getParameter("name");
            String birthYearStr = request.getParameter("birthYear");
            Integer birthYear = birthYearStr != null && !birthYearStr.isEmpty()
                    ? Integer.parseInt(birthYearStr) : null;

            if (starName == null || starName.trim().isEmpty()) {
                result.addProperty("status", "fail");
                result.addProperty("message", "Star name is required");
                out.write(result.toString());
                return;
            }

            String newStarId = generateStarId();

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO stars (id, name, birthYear) VALUES (?, ?, ?)")) {
                stmt.setString(1, newStarId);
                stmt.setString(2, starName);
                if (birthYear != null) {
                    stmt.setInt(3, birthYear);
                } else {
                    stmt.setNull(3, Types.INTEGER);
                }

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    result.addProperty("status", "success");
                    result.addProperty("message",
                            "Star '" + starName + "' added successfully with ID: " + newStarId);
                } else {
                    result.addProperty("status", "fail");
                    result.addProperty("message", "Failed to add star");
                }
            }
        } catch (NumberFormatException e) {
            result.addProperty("status", "fail");
            result.addProperty("message", "Invalid birth year format");
        } catch (SQLException e) {
            e.printStackTrace();
            result.addProperty("status", "fail");
            result.addProperty("message", "Database error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            result.addProperty("status", "fail");
            result.addProperty("message", "Error: " + e.getMessage());
        }

        out.write(result.toString());
    }

    private String generateStarId() throws SQLException {
        int maxNum = 0;
        String sql =
                "SELECT MAX(CAST(SUBSTRING(id,3) AS UNSIGNED)) AS maxNum " +
                "FROM stars " +
                "WHERE id LIKE 'nm%'";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                maxNum = rs.getInt("maxNum");
            }
        }
        int newNum = maxNum + 1;
        return "nm" + String.format("%07d", newNum);
    }
}
