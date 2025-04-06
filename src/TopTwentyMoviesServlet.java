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

// Declaring a WebServlet called TopTwentyMoviesServlet, which maps to url "/api/movies-home"
@WebServlet(name = "TopTwentyMoviesServlet", urlPatterns = "/api/movies-home")
public class TopTwentyMoviesServlet extends HttpServlet {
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

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
            // Get a connection from dataSource

            // Run a query that gets the Top 20 movies' information.
            String movieQuery = "SELECT id, title, year, director, rating FROM movies AS m JOIN ratings AS r ON r.movieId = m.id ORDER BY rating DESC LIMIT 20;";
            PreparedStatement movieStatement = conn.prepareStatement(movieQuery);
            ResultSet rsMovie = movieStatement.executeQuery();

            JsonArray movies = new JsonArray();
            while (rsMovie.next()) {
                JsonObject movie = new JsonObject();
                String movieId = rsMovie.getString("id");
                String movieTitle = rsMovie.getString("title");
                String movieYear = rsMovie.getString("year");
                String movieDirector = rsMovie.getString("director");
                String movieRating = rsMovie.getString("rating");
                movie.addProperty("movie_id", movieId);
                movie.addProperty("movie_title", movieTitle);
                movie.addProperty("movie_year", movieYear);
                movie.addProperty("movie_director", movieDirector);
                movie.addProperty("movie_rating", movieRating);

                // Extract this movie ID. Use it to get the genres and stars information.
                String genreQuery = "SELECT name FROM genres AS g JOIN genres_in_movies AS gim ON gim.genreId = g.id WHERE gim.movieId = ? LIMIT 3;";
                PreparedStatement genreStatement = conn.prepareStatement(genreQuery);
                genreStatement.setString(1, movieId);
                ResultSet rsGenre = genreStatement.executeQuery();
                JsonArray genres = new JsonArray();
                while (rsGenre.next()) {
                    String genre = rsGenre.getString("name");
                    genres.add(genre);
                }
                movie.add("genres", genres);
                rsGenre.close();
                genreStatement.close();

                // Add the stars.
                String starQuery = "SELECT s.id, name FROM stars AS s JOIN stars_in_movies AS sim ON sim.starId = s.id WHERE sim.movieId = ? LIMIT 3;";
                PreparedStatement starStatement = conn.prepareStatement(starQuery);
                starStatement.setString(1, movieId);
                ResultSet rsStar = starStatement.executeQuery();
                JsonArray stars = new JsonArray();
                while (rsStar.next()) {
                    JsonObject star = new JsonObject();
                    String id = rsStar.getString("s.id");
                    String name = rsStar.getString("name");
                    star.addProperty("star_id", id);
                    star.addProperty("star_name", name);
                    stars.add(star);
                }
                movie.add("stars", stars);
                rsStar.close();
                starStatement.close();

                // Add the movie to the JsonArray.
                movies.add(movie);
            }

            rsMovie.close();
            movieStatement.close();

            // Write JSON string to output
            out.write(movies.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Log error to localhost log
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
        // Always remember to close db connection after usage. Here it's done by try-with-resources
    }
}