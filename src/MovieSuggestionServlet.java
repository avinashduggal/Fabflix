// Code adapted from CS122B Project 4 autocomplete Example.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet(name = "MovieSuggestionServlet", urlPatterns = "/api/movie-suggestion")
public class MovieSuggestionServlet extends HttpServlet {
    private DataSource dataSource;

    @Override
    public void init() {
        try {
            dataSource = (DataSource)new InitialContext()
                    .lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String query = req.getParameter("query");
        JsonArray suggestions = new JsonArray();

        if (query != null && query.trim().length() >= 3) {
            String booleanQuery = "+" + query.trim().replaceAll("\\s+", "* +") + "*";
            String sql = "SELECT id, title FROM movies " +
                    "WHERE MATCH(title) AGAINST(? IN BOOLEAN MODE) " +
                    "LIMIT 10";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, booleanQuery);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        JsonObject obj = new JsonObject();
                        obj.addProperty("value", rs.getString("title"));
                        JsonObject data = new JsonObject();
                        data.addProperty("movieId", rs.getString("id"));
                        obj.add("data", data);
                        suggestions.add(obj);
                    }
                }
            } catch (SQLException e) {
                resp.sendError(500, e.getMessage());
                return;
            }
        }
        resp.setContentType("application/json");
        resp.getWriter().write(suggestions.toString());
    }
}
