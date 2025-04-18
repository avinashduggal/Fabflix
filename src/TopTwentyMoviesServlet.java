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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utility.UtilityFunctions;

@WebServlet(name = "TopTwentyMoviesServlet", urlPatterns = "/api/movies-home")
public class TopTwentyMoviesServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] MOVIE_FIELDS = {"title", "year", "director", "rating"};
    private static final String MOVIE_QUERY = "SELECT id, " + String.join(", ", MOVIE_FIELDS) + " FROM movies AS m JOIN ratings AS r ON r.movieId = m.id ORDER BY rating DESC LIMIT 20;";
    private static final String[] GENRE_FIELDS = {"name"};
    private static final String GENRE_QUERY = "SELECT " + String.join(", ", GENRE_FIELDS) + " FROM genres AS g JOIN genres_in_movies AS gim ON gim.genreId = g.id WHERE gim.movieId = ? LIMIT 3;";
    private static final String[] STAR_FIELDS = {"id", "name"};
    private static final String STAR_QUERY = "SELECT " + String.join(", ", STAR_FIELDS) + "  FROM stars AS s JOIN stars_in_movies AS sim ON sim.starId = id WHERE sim.movieId = ? LIMIT 3;";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        try (Connection conn = dataSource.getConnection();
             PreparedStatement movieStatement = conn.prepareStatement(MOVIE_QUERY);
             ResultSet rsMovie = movieStatement.executeQuery();
             PreparedStatement genreStatement = conn.prepareStatement(GENRE_QUERY);
             PreparedStatement starStatement = conn.prepareStatement(STAR_QUERY)) {
            JsonArray movies = new JsonArray();
            while (rsMovie.next()) {
                JsonObject movie = new JsonObject();
                String movieId = rsMovie.getString("id");
                movie.addProperty("movie_id", movieId);
                UtilityFunctions.addFieldPropertiesWithArray(rsMovie, MOVIE_FIELDS, movie, "movie");

                genreStatement.setString(1, movieId);
                JsonArray genres = new JsonArray();
                try (ResultSet rsGenre = genreStatement.executeQuery()) {
                    while (rsGenre.next()) {
                        String genre = rsGenre.getString("name");
                        genres.add(genre);
                    }
                }
                movie.add("genres", genres);

                starStatement.setString(1, movieId);
                JsonArray stars = new JsonArray();
                try (ResultSet rsStar = starStatement.executeQuery()) {
                    while (rsStar.next()) {
                        JsonObject star = new JsonObject();
                        UtilityFunctions.addFieldPropertiesWithArray(rsStar, STAR_FIELDS, star, "star");
                        stars.add(star);
                    }
                }
                movie.add("stars", stars);

                movies.add(movie);
            }

            UtilityFunctions.reportSuccess(movies, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}