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
    private static final String[] MOVIE_FIELDS = {"title", "year", "director"};
    private static final String MOVIE_QUERY_1 =
            "SELECT m.id, " + String.join(", ", MOVIE_FIELDS) + ", r.rating " +
            "FROM movies AS m " +
            "LEFT JOIN ratings AS r ON r.movieId = m.id ";
    private static final String[] GENRE_FIELDS = {"id", "name"};
    private static final String GENRE_QUERY =
            "SELECT g.id, g.name " + String.join(", ", GENRE_FIELDS) + " " +
            "FROM genres AS g " +
            "JOIN genres_in_movies AS gim ON gim.genreId = g.id " +
            "WHERE gim.movieId = ? " +
            "ORDER BY name ASC LIMIT 3;";
    private static final String[] STAR_FIELDS = {"id", "name"};
    private static final String STAR_QUERY =
            "SELECT " + String.join(", ", STAR_FIELDS) + " " +
            "FROM stars AS s " +
            "JOIN stars_in_movies AS sim ON sim.starId = s.id " +
            "JOIN stars_in_movies AS sim2 ON sim2.starId = s.id " +
            "WHERE sim.movieId = ? " +
            "GROUP BY s.id " +
            "ORDER BY COUNT(sim2.movieId) DESC, s.name ASC LIMIT 3;";

    private static final String COUNT_QUERY_1 =
            "SELECT COUNT(*) as total " +
            "FROM movies AS m " +
            "LEFT JOIN ratings AS r ON r.movieId = m.id ";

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
            JsonObject genre = new JsonObject();
            genre.addProperty("genre_id",   rsGenre.getString("id"));
            genre.addProperty("genre_name", rsGenre.getString("name"));
            genres.add(genre);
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

    public String searchArgument(HttpSession session) {
        String whereArgument = "";
        ArrayList<String> fields = new ArrayList<>();
        String star = session.getAttribute("star").toString();
        if (!star.isEmpty()) {
            whereArgument +=
                    "JOIN stars_in_movies AS sim ON sim.movieId = m.id " +
                    "JOIN stars AS s ON sim.starId = s.id ";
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
        return whereArgument;
    }

    public String browseArgument(HttpSession session) {
        String whereArgument;
        String genre = session.getAttribute("genre").toString();
        if (!genre.isEmpty()) {
            whereArgument =
                    "JOIN genres_in_movies AS gim ON gim.movieId = m.id " +
                    "WHERE gim.genreId = " + genre;
        } else {
            String titleCharacter = session.getAttribute("title-character").toString();
            if (titleCharacter.equals("*"))
                whereArgument = "WHERE title REGEXP '^[^a-zA-Z0-9]'";
            else
                whereArgument = "WHERE title LIKE '" + titleCharacter + "%'";
        }
        return whereArgument;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String whereArgument = "";
        HttpSession session = request.getSession();

        int pageSize = Integer.parseInt(session.getAttribute("pageSize").toString());
        int page = Integer.parseInt(session.getAttribute("currentPage").toString());
        System.out.println(page);
        int offset = (page - 1) * pageSize;

        String primary = session.getAttribute("primaryField").toString();
        String secondary = session.getAttribute("secondaryField").toString();
        String primaryOrd = session.getAttribute("primaryOrd").toString();
        String secondaryOrd = session.getAttribute("secondaryOrd").toString();

        if (!primary.matches("title|rating")) primary = "rating";
        if (!secondary.matches("title|rating")) secondary = primary.equals("title") ? "rating" : "title";

        primaryOrd = primaryOrd.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        secondaryOrd = secondaryOrd.equalsIgnoreCase("ASC") ? "ASC" : "DESC";

        String orderByClause = " ORDER BY " + primary + " " + primaryOrd + ", " + secondary + " " + secondaryOrd;
        String limitClause = " LIMIT " + pageSize + " OFFSET " + offset;

        String listType = session.getAttribute("list-type") != null ?
                session.getAttribute("list-type").toString() : "";
        System.out.println("List Type:" + listType);
        if (listType.equals("search"))
            whereArgument = searchArgument(session);
        else if (listType.equals("browse")) {
            whereArgument = browseArgument(session);
        }

        try (Connection conn = dataSource.getConnection()) {
            int totalMovies = 0;
            try (PreparedStatement countStatement = conn.prepareStatement(COUNT_QUERY_1 + whereArgument)) {
                ResultSet rsCount = countStatement.executeQuery();
                if (rsCount.next()) {
                    totalMovies = rsCount.getInt("total");
                }
                System.out.println("Total Movies: " + totalMovies);
            }

            try (PreparedStatement movieStatement =
                         conn.prepareStatement(MOVIE_QUERY_1 + whereArgument + orderByClause + limitClause);
                 ResultSet rsMovie = movieStatement.executeQuery();
                 PreparedStatement genreStatement = conn.prepareStatement(GENRE_QUERY);
                 PreparedStatement starStatement = conn.prepareStatement(STAR_QUERY)) {
                System.out.println(MOVIE_QUERY_1 + whereArgument + orderByClause + limitClause);
                JsonArray movies = new JsonArray();
                while (rsMovie.next()) {
                    JsonObject movie = new JsonObject();
                    String movieId = rsMovie.getString("id");
                    movie.addProperty("movie_id", movieId);
                    UtilityFunctions.addFieldPropertiesWithArray(rsMovie, MOVIE_FIELDS, movie, "movie");
                    String rating = rsMovie.getString("rating");
                    movie.addProperty("movie_rating", rsMovie.wasNull() ? "N/A" : rating);
                    addArrayField(genreStatement, movieId, movie, "genres", Retrievals::retrieveGenres);
                    addArrayField(starStatement, movieId, movie, "stars", Retrievals::retrieveStars);
                    movies.add(movie);
                }

                JsonObject result = new JsonObject();
                result.add("movies", movies);
                result.addProperty("totalMovies", totalMovies);
                result.addProperty("pageSize", pageSize);
                result.addProperty("currentPage", page);
                result.addProperty("totalPages", (int) Math.ceil((double) totalMovies / pageSize));

                UtilityFunctions.reportSuccess(result, response);
            }
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
    }
}