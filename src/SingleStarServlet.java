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

// Declaring a WebServlet called SingleStarServlet, which maps to url "/api/single-star"
@WebServlet(name = "SingleStarServlet", urlPatterns = "/api/single-star")
public class SingleStarServlet extends HttpServlet {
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

            // Get the star information first.
            String starQuery = "SELECT id, name, birthYear FROM stars WHERE id = ?";
            PreparedStatement starStatement = conn.prepareStatement(starQuery);
            starStatement.setString(1, id);
            ResultSet rsStar = starStatement.executeQuery();

            // Create the star JSON object.
            JsonObject star = new JsonObject();

            if (rsStar.next()) {
                // Add the name and birth year. This only needs to be done once.
                String starName = rsStar.getString("name");
                star.addProperty("star_name", starName);

                String starBirthYear = rsStar.getString("birthYear");
                if (rsStar.wasNull()) {
                    star.addProperty("star_birth_year", "N/A");
                }
                else {
                    star.addProperty("star_birth_year", starBirthYear);
                }

                String movieQuery = "SELECT m.id, m.title FROM movies AS m JOIN stars_in_movies AS sim ON m.id = sim.movieId WHERE sim.starId = ?;";
                PreparedStatement movieStatement = conn.prepareStatement(movieQuery);
                movieStatement.setString(1, id);
                ResultSet rsMovies = movieStatement.executeQuery();

                // Generate the list of movies.
                JsonArray movies = new JsonArray();
                while (rsMovies.next()) {
                    String movieID = rsMovies.getString("id");
                    String movieTitle = rsMovies.getString("title");

                    JsonObject movieObj = new JsonObject();
                    movieObj.addProperty("movie_id", movieID);
                    movieObj.addProperty("movie_title", movieTitle);
                    movies.add(movieObj);
                }
                star.add("movies", movies);

                rsMovies.close();
                movieStatement.close();
            }

            rsStar.close();
            starStatement.close();

            // Write JSON string to output
            out.write(star.toString());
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