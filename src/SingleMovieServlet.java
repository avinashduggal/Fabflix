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

    private void addField(Connection conn, String id, String mainTable, String jointTable, String jointField, JsonObject movie) throws Exception {
        String genreQuery = "SELECT name FROM " + mainTable + " AS mt JOIN " + jointTable + " AS jt ON jt." + jointField + " = mt.id WHERE jt.movieId = ?;";
        try (PreparedStatement statement = conn.prepareStatement(genreQuery)) {
            statement.setString(1, id);
            try(ResultSet rs = statement.executeQuery()) {
                JsonArray fields = new JsonArray();
                while (rs.next()) {
                    String field = rs.getString("name");
                    fields.add(field);
                }
                movie.add(mainTable, fields);
            }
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

        // Print to STDOUT.
        try(PrintWriter out = response.getWriter()) {
            // Get a connection from dataSource.
            try(Connection conn = dataSource.getConnection()) {
                // Construct a query with parameter represented by "?"
                String movieQuery = "SELECT title, year, director, rating FROM movies AS m JOIN ratings AS r ON r.movieId = m.id WHERE m.id = ?;";

                // Declare our statement.
                try (PreparedStatement movieStatement = conn.prepareStatement(movieQuery)) {
                    // Set the parameter represented by "?" in the query to the id we get from url,
                    movieStatement.setString(1, id);

                    // Perform the query.
                    try(ResultSet rsMovie = movieStatement.executeQuery()) {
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
                            try (PreparedStatement genreStatement = conn.prepareStatement(genreQuery)) {
                                genreStatement.setString(1, id);
                                try(ResultSet rsGenre = genreStatement.executeQuery()) {
                                    JsonArray genres = new JsonArray();
                                    while (rsGenre.next()) {
                                        String genre = rsGenre.getString("name");
                                        genres.add(genre);
                                    }
                                    movie.add("genres", genres);
                                }
                            }

                            // Add the stars.
                            String starQuery = "SELECT name FROM stars AS s JOIN stars_in_movies AS sim ON sim.starId = s.id WHERE sim.movieId = ?;";
                            try (PreparedStatement starStatement = conn.prepareStatement(starQuery)) {
                                starStatement.setString(1, id);
                                try(ResultSet rsStar = starStatement.executeQuery()) {
                                    JsonArray stars = new JsonArray();
                                    while (rsStar.next()) {
                                        String star = rsStar.getString("name");
                                        stars.add(star);
                                    }
                                    movie.add("stars", stars);
                                }
                            }
                        }
                        // Write JSON string to output
                        out.write(movie.toString());
                    }
                }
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
            }
        }
    }
}