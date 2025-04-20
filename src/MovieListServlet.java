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
import java.sql.SQLException;
import java.util.ArrayList;

import jakarta.servlet.http.HttpSession;
import utility.UtilityFunctions;

@WebServlet(name = "MovieListServlet", urlPatterns = "/api/movie-list")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] MOVIE_FIELDS = {"title", "year", "director", "rating"};
    private static final String MOVIE_QUERY_1 = "SELECT m.id, " + String.join(", ", MOVIE_FIELDS) + " FROM movies AS m JOIN ratings AS r ON r.movieId = m.id ";
    private static final String MOVIE_QUERY_2 = " ORDER BY rating DESC LIMIT 20;";
    private static final String[] GENRE_FIELDS = {"name"};
    private static final String GENRE_QUERY = "SELECT " + String.join(", ", GENRE_FIELDS) + " FROM genres AS g JOIN genres_in_movies AS gim ON gim.genreId = g.id WHERE gim.movieId = ? LIMIT 3;";
    private static final String[] STAR_FIELDS = {"id", "name"};
    private static final String STAR_QUERY = "SELECT " + String.join(", ", STAR_FIELDS) + "  FROM stars AS s JOIN stars_in_movies AS sim ON sim.starId = id WHERE sim.movieId = ? LIMIT 3;";

    private static final String[] SEARCH_FIELDS = {"title", "year", "director", "star"};

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    public interface RetrieveFunction {
        void retrieve(ResultSet rs, JsonArray jsonArray) throws SQLException;
    }

    public static class Retrievals {
        static void retrieveGenres(ResultSet rsGenre, JsonArray genres) throws SQLException {
            genres.add(rsGenre.getString("name"));
        }

        static void retrieveStars(ResultSet rsStar, JsonArray stars) throws SQLException {
            JsonObject star = new JsonObject();
            UtilityFunctions.addFieldPropertiesWithArray(rsStar, STAR_FIELDS, star, "star");
            stars.add(star);
        }
    }

    public void addArrayField(PreparedStatement statement, String movieId, JsonObject movie, String property, RetrieveFunction func) throws SQLException {
        statement.setString(1, movieId);
        JsonArray array = new JsonArray();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                func.retrieve(rs, array);
            }
        }
        movie.add(property, array);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        System.out.println("Was this called?");
        response.setContentType("application/json");

        String whereArgument = "";
        HttpSession session = request.getSession();
        if (session.getAttribute("list-type").equals("search")) {
            ArrayList<String> fields = new ArrayList<>();
            String star = session.getAttribute("star").toString();
            if (!star.isEmpty()) {
                whereArgument += "JOIN stars_in_movies AS sim ON sim.movieId = m.id JOIN stars AS s ON sim.starId = s.id ";
                fields.add("s.name LIKE '%" + star + "%'");
            }
            String title = session.getAttribute("title").toString();
            if (!title.isEmpty())
                fields.add("title LIKE '%" + title + "%'");
            String year = session.getAttribute("year").toString();
            if (!year.isEmpty())
                fields.add("year = " + year);
            String director = session.getAttribute("director").toString();
            if (!director.isEmpty())
                fields.add("director LIKE '%" + director + "%'");
            if (!fields.isEmpty())
                whereArgument += "WHERE " + String.join(" AND ", fields);
        }
        try (Connection conn = dataSource.getConnection();
             PreparedStatement movieStatement = conn.prepareStatement(MOVIE_QUERY_1 + whereArgument + MOVIE_QUERY_2)) {
            System.out.println(movieStatement);
            JsonArray movies = new JsonArray();
            try (ResultSet rsMovie = movieStatement.executeQuery();
                 PreparedStatement genreStatement = conn.prepareStatement(GENRE_QUERY);
                 PreparedStatement starStatement = conn.prepareStatement(STAR_QUERY)) {
                while (rsMovie.next()) {
                    JsonObject movie = new JsonObject();
                    String movieId = rsMovie.getString("id");
                    movie.addProperty("movie_id", movieId);
                    UtilityFunctions.addFieldPropertiesWithArray(rsMovie, MOVIE_FIELDS, movie, "movie");
                    addArrayField(genreStatement, movieId, movie, "genres", Retrievals::retrieveGenres);
                    addArrayField(starStatement, movieId, movie, "stars", Retrievals::retrieveStars);
                    movies.add(movie);
                }
            }
            System.out.println(movies);
            UtilityFunctions.reportSuccess(movies, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}