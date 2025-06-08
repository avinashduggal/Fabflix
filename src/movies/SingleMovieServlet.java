package movies;// Code adopted from the Java Servlet CS 122B example.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import movies.utility.UtilityFunctions;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] MOVIE_FIELDS = {"title", "year", "director", "rating"};
    private static final String MOVIE_QUERY =
            "SELECT " + String.join(", ", MOVIE_FIELDS) + " " +
            "FROM movies AS m " +
            "LEFT JOIN ratings AS r ON r.movieId = m.id " +
            "WHERE m.id = ?;";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private void addGenresArray(Connection conn, String id, JsonObject movie) throws Exception {
        String query =
                "SELECT g.id, g.name " +
                "FROM genres AS g " +
                "JOIN genres_in_movies AS gm ON gm.genreId = g.id " +
                "WHERE gm.movieId = ? " +
                "ORDER BY g.name ASC;";

        JsonArray genres = new JsonArray();
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    JsonObject genreObj = new JsonObject();
                    genreObj.addProperty("id", rs.getString("id"));
                    genreObj.addProperty("name", rs.getString("name"));
                    genres.add(genreObj);
                }
            }
        }
        movie.add("genres", genres);
    }

    private void addStarsArray(Connection conn, String id, JsonObject movie) throws Exception {
        String query =
                "SELECT s.id, s.name, COUNT(sim2.movieId) as movieCount " +
                "FROM stars AS s " +
                "JOIN stars_in_movies AS sim ON s.id = sim.starId " +
                "JOIN stars_in_movies AS sim2 ON s.id = sim2.starId " +
                "WHERE sim.movieId = ? " +
                "GROUP BY s.id, s.name " +
                "ORDER BY movieCount DESC, s.name ASC;";

        JsonArray stars = new JsonArray();
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    JsonObject starObj = new JsonObject();
                    starObj.addProperty("star_id", rs.getString("id"));
                    starObj.addProperty("star_name", rs.getString("name"));
                    starObj.addProperty("movie_count", rs.getInt("movieCount"));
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
                    movie.addProperty("movie_title", rsMovie.getString("title"));
                    movie.addProperty("movie_year", rsMovie.getInt("year"));
                    movie.addProperty("movie_director", rsMovie.getString("director"));
                    String rating = rsMovie.getString("rating");
                    movie.addProperty("movie_rating", rsMovie.wasNull() ? "N/A" : rating);

                    addGenresArray(conn, id, movie);
                    addStarsArray(conn, id, movie);
                }
            }
            UtilityFunctions.reportSuccess(movie, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}