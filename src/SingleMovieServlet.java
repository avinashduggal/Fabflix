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

// Declaring a WebServlet called SingleMovieServlet, which maps to url "/api/single-movie"
@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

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

    private void addFieldArray(Connection conn, String id, String mainTable, String jointTable, String jointField, JsonObject movie) throws Exception {
        String query = "SELECT name FROM " + mainTable + " AS mt JOIN " + jointTable + " AS jt ON jt." + jointField + " = mt.id WHERE jt.movieId = ?;";
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                JsonArray fields = new JsonArray();
                while (rs.next()) {
                    String field = rs.getString("name");
                    fields.add(field);
                }
                movie.add(mainTable, fields);
            }
        }
    }

    private void addStarsArray(Connection conn, String id, JsonObject movie) throws Exception {
        String starQuery = "SELECT s.id, s.name FROM stars s JOIN stars_in_movies sim ON s.id = sim.starId WHERE sim.movieId = ?;";
        try (PreparedStatement statement = conn.prepareStatement(starQuery)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                JsonArray stars = new JsonArray();
                while (rs.next()) {
                    JsonObject starObj = new JsonObject();
                    starObj.addProperty("star_id", rs.getString("id"));
                    starObj.addProperty("star_name", rs.getString("name"));
                    stars.add(starObj);
                }
                movie.add("stars", stars);
            }
        }
    }

    private void addFieldProperty(ResultSet rs, String field, JsonObject movie) throws Exception {
        String fieldData = rs.getString(field);
        movie.addProperty("movie_" + field, fieldData);
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type

        // Retrieve parameter id from url request.
        String id = request.getParameter("id");

        // The log message can be found in localhost log.
        request.getServletContext().log("getting id: " + id);

        // Print to STDOUT.
        try (PrintWriter out = response.getWriter()) {
            // Get a connection from dataSource.
            try (Connection conn = dataSource.getConnection()) {
                // Construct a query with parameter represented by "?"
                String movieQuery = "SELECT title, year, director, rating FROM movies AS m JOIN ratings AS r ON r.movieId = m.id WHERE m.id = ?;";

                // Declare our statement.
                try (PreparedStatement movieStatement = conn.prepareStatement(movieQuery)) {
                    // Set the parameter represented by "?" in the query to the id we get from url.
                    movieStatement.setString(1, id);

                    // Perform the query.
                    try (ResultSet rsMovie = movieStatement.executeQuery()) {
                        JsonObject movie = new JsonObject();
                        if (rsMovie.next()) {
                            // Add the title, year, director, and rating.
                            addFieldProperty(rsMovie, "title", movie);
                            addFieldProperty(rsMovie, "year", movie);
                            addFieldProperty(rsMovie, "director", movie);
                            addFieldProperty(rsMovie, "rating", movie);

                            // Add the genres.
                            addFieldArray(conn, id, "genres", "genres_in_movies", "genreId", movie);
                            // Add the stars (with id and name) using a specialized method.
                            addStarsArray(conn, id, movie);
                        }
                        // Write JSON string to output.
                        out.write(movie.toString());
                    }
                }
                // Set response status to 200 (OK).
                response.setStatus(200);
            } catch (Exception e) {
                // Write error message JSON object to output.
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("errorMessage", e.getMessage());
                out.write(jsonObject.toString());

                // Log error to localhost log.
                request.getServletContext().log("Error:", e);
                // Set response status to 500 (Internal Server Error).
                response.setStatus(500);
            }
        }
    }
}
