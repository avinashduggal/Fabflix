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

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type

        // Retrieve parameter id from url request.
        String id = request.getParameter("id");

        // The log message can be found in localhost log
        request.getServletContext().log("getting id: " + id);

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
            // Get a connection from dataSource

            // Construct a query with parameter represented by "?"
            String movieQuery = "SELECT title, year, director, rating FROM movies AS m JOIN ratings AS r ON r.movieId = m.id WHERE m.id = ?;";

            // Declare our statement
            PreparedStatement movieStatement = conn.prepareStatement(movieQuery);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            movieStatement.setString(1, id);

            // Perform the query
            ResultSet rsMovie = movieStatement.executeQuery();

            JsonObject movie = new JsonObject();
            if (rsMovie.next()) {
                // Add the title, year, director, and rating. This only needs to be done once.
                String movieTitle = rsMovie.getString("title");
                String movieYear = rsMovie.getString("year");
                String movieDirector = rsMovie.getString("director");
                String movieRating = rsMovie.getString("rating");
                movie.addProperty("movie_title", movieTitle);
                movie.addProperty("movie_year", movieYear);
                movie.addProperty("movie_director", movieDirector);
                movie.addProperty("movie_rating", movieRating);

                // Add the genres.
                String genreQuery = "SELECT name FROM genres AS g JOIN genres_in_movies AS gim ON gim.genreId = g.id WHERE gim.movieId = ?;";
                PreparedStatement genreStatement = conn.prepareStatement(genreQuery);
                genreStatement.setString(1, id);
                ResultSet rsGenre = genreStatement.executeQuery();
                JsonArray genres = new JsonArray();
                while (rsGenre.next()) {
                    String genre = rsGenre.getString("name");
                    genres.add(genre);
                }
                movie.addProperty("genres", genres);
                rsGenre.close();
                genreStatement.close();

                // Add the stars.
                String starQuery = "SELECT name FROM stars AS s JOIN stars_in_movies AS sim ON sim.starId = s.id WHERE sim.movieId = ?;";
                PreparedStatement starStatement = conn.prepareStatement(starQuery);
                starStatement.setString(1, id);
                ResultSet rsStar = starStatement.executeQuery();
                JsonArray stars = new JsonArray();
                while (rsStar.next()) {
                    String star = rsStar.getString("name");
                    stars.add(star);
                }
                movie.addProperty("stars", stars);
                rsStar.close();
                starStatement.close();
            }
            rsMovie.close();
            movieStatement.close();

            // Write JSON string to output
            out.write(jsonArray.toString());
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