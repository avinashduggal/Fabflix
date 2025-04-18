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
import utility.UtilityFunctions;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// Declaring a WebServlet called SingleMovieServlet, which maps to url "/api/single-movie"
@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] movieFields = {"title", "year", "director", "rating"};
    private static final String MOVIE_QUERY = "SELECT " + String.join(", ", movieFields) + " FROM movies AS m JOIN ratings AS r ON r.movieId = m.id WHERE m.id = ?;";
    private static final String STAR_QUERY = "SELECT s.id, s.name FROM stars s JOIN stars_in_movies sim ON s.id = sim.starId WHERE sim.movieId = ?;";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private void addFieldArray(Connection conn, String id, String mainTable, String jointTable, String jointField, JsonObject movie) throws Exception {
        String query = "SELECT name FROM " + mainTable + " AS mt JOIN " + jointTable + " AS jt ON jt." + jointField + " = mt.id WHERE jt.movieId = ?;";
        JsonArray fields = new JsonArray();
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    String field = rs.getString("name");
                    fields.add(field);
                }
            }
        }
        movie.add(mainTable, fields);
    }

    private void addStarsArray(Connection conn, String id, JsonObject movie) throws Exception {
        JsonArray stars = new JsonArray();
        try (PreparedStatement statement = conn.prepareStatement(STAR_QUERY)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    JsonObject starObj = new JsonObject();
                    UtilityFunctions.addFieldProperty(rs, "id", starObj, "star");
                    UtilityFunctions.addFieldProperty(rs, "name", starObj, "star");
                    stars.add(starObj);
                }
            }
        }
        movie.add("stars", stars);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        String id = request.getParameter("id");
        request.getServletContext().log("getting id: " + id);

        try (Connection conn = dataSource.getConnection(); PreparedStatement movieStatement = conn.prepareStatement(MOVIE_QUERY)) {
            movieStatement.setString(1, id);
            JsonObject movie = new JsonObject();
            try (ResultSet rsMovie = movieStatement.executeQuery()) {
                if (rsMovie.next()) {
                    for (String field : movieFields)
                        UtilityFunctions.addFieldProperty(rsMovie, field, movie, "movie");

                    // Add the genres.
                    addFieldArray(conn, id, "genres", "genres_in_movies", "genreId", movie);
                    // Add the stars (with id and name) using a specialized method.
                    addStarsArray(conn, id, movie);
                }
            }
            UtilityFunctions.reportSuccess(movie, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}
