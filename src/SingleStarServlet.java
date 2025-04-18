// Code adopted from the Java Servlet CS 122B example.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utility.UtilityFunctions;

// Declaring a WebServlet called SingleStarServlet, which maps to url "/api/single-star"
@WebServlet(name = "SingleStarServlet", urlPatterns = "/api/single-star")
public class SingleStarServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String STAR_QUERY = "SELECT id, name, birthYear FROM stars WHERE id = ?";
    private static final String MOVIE_QUERY = "SELECT m.id, m.title FROM movies AS m JOIN stars_in_movies AS sim ON m.id = sim.movieId WHERE sim.starId = ?;";

    // Create a dataSource.
    private DataSource dataSource;

    // Initialize with a connection to the moviedb database.
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private void addMoviesArray(Connection conn, String id, JsonObject star) throws Exception {
        JsonArray movies = new JsonArray();
        try (PreparedStatement statement = conn.prepareStatement(MOVIE_QUERY)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    JsonObject movieObj = new JsonObject();
                    UtilityFunctions.addFieldProperty(rs, "id", movieObj, "movie");
                    UtilityFunctions.addFieldProperty(rs, "title", movieObj, "movie");
                    movies.add(movieObj);
                }
            }
        }
        star.add("movies", movies);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type

        String id = request.getParameter("id");
        request.getServletContext().log("getting id: " + id);

        try (Connection conn = dataSource.getConnection(); PreparedStatement starStatement = conn.prepareStatement(STAR_QUERY)) {
            starStatement.setString(1, id);
            JsonObject star = new JsonObject();
            try (ResultSet rsStar = starStatement.executeQuery()) {
                if (rsStar.next()) {
                    UtilityFunctions.addFieldProperty(rsStar, "name", star, "star");
                    String starBirthYear = rsStar.getString("birthYear");
                    star.addProperty("star_birth_year", rsStar.wasNull() ? "N/A" : starBirthYear );

                    addMoviesArray(conn, id, star);
                }
            }
            UtilityFunctions.reportSuccess(star, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}