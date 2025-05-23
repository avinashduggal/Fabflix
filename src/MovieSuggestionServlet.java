// Code adopted from Project 4 autocomplete Example

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

@WebServlet(name = "MovieSuggestionServlet", urlPatterns = "/api/movie-suggestion")
public class MovieSuggestionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DataSource dataSource;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            dataSource = (DataSource) new InitialContext()
                    .lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String query = request.getParameter("query");
        JsonArray jsonArray = new JsonArray();

        if (query == null || query.trim().length() < 3) {
            response.getWriter().write(jsonArray.toString());
            return;
        }

        try {
            searchMovies(query.trim(), jsonArray);
            response.getWriter().write(jsonArray.toString());
        } catch (Exception e) {
            log("Error in MovieSuggestionServlet", e);
            response.sendError(500, e.getMessage());
        }
    }

    private void searchMovies(String query, JsonArray jsonArray) throws Exception {
        String[] tokens = query.toLowerCase().split("\\s+");
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT m.id, m.title FROM movies m WHERE "
        );
        for (int i = 0; i < tokens.length; i++) {
            if (i > 0) sql.append(" AND ");
            sql.append("LOWER(m.title) LIKE ?");
        }
        sql.append(" ORDER BY m.title LIMIT 10");

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < tokens.length; i++) {
                stmt.setString(i + 1, "%" + tokens[i] + "%");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    jsonArray.add(makeSuggestion(rs));
                }
            }
        }
    }

    private JsonObject makeSuggestion(ResultSet rs) throws Exception {
        JsonObject obj = new JsonObject();
        obj.addProperty("value", rs.getString("title"));

        JsonObject data = new JsonObject();
        data.addProperty("movieId", rs.getString("id"));
        obj.add("data", data);

        return obj;
    }
}