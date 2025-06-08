package movies;// Code adopted from the Java Servlet CS 122B example.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import common.JwtUtil;
import io.jsonwebtoken.Claims;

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

import movies.utility.UtilityFunctions;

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
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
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

    private static class QueryData {
        String sqlClause;
        ArrayList<Object> parameters;

        QueryData(String sqlClause, ArrayList<Object> parameters) {
            this.sqlClause = sqlClause;
            this.parameters = parameters;
        }
    }

    public QueryData fulltextSearchArgument(Claims claims) {
        StringBuilder whereClause = new StringBuilder();
        ArrayList<Object> params = new ArrayList<>();

        String query = claims.get("query") != null ?
                claims.get("query").toString().trim() : "";

        if (!query.isEmpty()) {
            String[] keywords = query.split("\\s+");

            StringBuilder matchClause = new StringBuilder();
            for (int i = 0; i < keywords.length; i++) {
                if (i > 0) {
                    matchClause.append(" ");
                }
                matchClause.append("+").append(keywords[i]).append("*");
            }

            whereClause.append("WHERE (MATCH(m.title) AGAINST(? IN BOOLEAN MODE) OR ");
            whereClause.append("m.title LIKE CONCAT('%', ?, '%') OR ");
            whereClause.append("edth(LOWER(m.title), LOWER(?), CEIL(0.3 * CHAR_LENGTH(?))) = 1)");

            params.add(matchClause.toString());
            params.add(query);
            params.add(query);
            params.add(query);
        }

        return new QueryData(whereClause.toString(), params);
    }

    public QueryData searchArgument(Claims claims) {
        StringBuilder whereClause = new StringBuilder();
        ArrayList<Object> params = new ArrayList<>();
        ArrayList<String> conditions = new ArrayList<>();

        String star = claims.get("star") != null ?
                claims.get("star").toString() : "";
        String title = claims.get("title") != null ?
                claims.get("title").toString() : "";
        String year = claims.get("year") != null ?
                claims.get("year").toString() : "";
        String director = claims.get("director") != null ?
                claims.get("director").toString() : "";

        boolean hasStarCondition = !star.isEmpty();
        boolean hasTitleCondition = !title.isEmpty();
        boolean hasYearCondition = !year.isEmpty();
        boolean hasDirectorCondition = !director.isEmpty();

        if (hasStarCondition) {
            whereClause.append("JOIN stars_in_movies AS sim ON sim.movieId = m.id ")
                    .append("JOIN stars AS s ON sim.starId = s.id ");
            conditions.add("(s.name LIKE ?)");
            params.add("%" + star + "%");
        }

        if (hasTitleCondition) {
            conditions.add("(title LIKE ?)");
            params.add("%" + title + "%");
        }

        if (hasYearCondition) {
            conditions.add("year = ?");
            try {
                params.add(Integer.parseInt(year));
            } catch (NumberFormatException e) {
                params.add(0);
            }
        }

        if (hasDirectorCondition) {
            conditions.add("(director LIKE ?)");
            params.add("%" + director + "%");
        }

        if (!conditions.isEmpty()) {
            whereClause.append("WHERE ").append(String.join(" AND ", conditions));
        }
        System.out.println(whereClause.toString());
        return new QueryData(whereClause.toString(), params);
    }

    public QueryData browseArgument(Claims claims) {
        StringBuilder whereClause = new StringBuilder();
        ArrayList<Object> params = new ArrayList<>();

        String genre = claims.get("genre") != null ?
                claims.get("genre").toString() : "";

        if (!genre.isEmpty()) {
            whereClause.append("JOIN genres_in_movies AS gim ON gim.movieId = m.id ")
                    .append("WHERE gim.genreId = ?");
            try {
                params.add(Integer.parseInt(genre));
            } catch (NumberFormatException e) {
                params.add(0);
            }
        } else {
            String titleCharacter = claims.get("title-character") != null ?
                    claims.get("title-character").toString() : "";
            if (titleCharacter.equals("*")) {
                whereClause.append("WHERE title REGEXP '^[^a-zA-Z0-9]'");
            } else if (!titleCharacter.isEmpty()) {
                whereClause.append("WHERE title LIKE ?");
                params.add(titleCharacter + "%");
            }
        }

        return new QueryData(whereClause.toString(), params);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = JwtUtil.getCookieValue(request, "jwtToken");
        if (token == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Claims claims = JwtUtil.validateToken(token);
        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int pageSize = claims.get("pageSize") != null ?
                Integer.parseInt(claims.get("pageSize").toString()) : 25;
        int page = claims.get("currentPage") != null ?
                Integer.parseInt(claims.get("currentPage").toString()) : 1;
        System.out.println("Current page: " + page);
        int offset = (page - 1) * pageSize;

        String primary = claims.get("primaryField") != null ?
                claims.get("primaryField").toString() : "rating";
        String secondary = claims.get("secondaryField") != null ?
                claims.get("secondaryField").toString() : "title";
        String primaryOrd = claims.get("primaryOrd") != null ?
                claims.get("primaryOrd").toString() : "DESC";
        String secondaryOrd = claims.get("secondaryOrd") != null ?
                claims.get("secondaryOrd").toString() : "ASC";

        if (!primary.matches("title|rating")) primary = "rating";
        if (!secondary.matches("title|rating")) secondary = primary.equals("title") ? "rating" : "title";

        primaryOrd = primaryOrd.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        secondaryOrd = secondaryOrd.equalsIgnoreCase("ASC") ? "ASC" : "DESC";

        String orderByClause = " ORDER BY " + primary + " " + primaryOrd + ", " + secondary + " " + secondaryOrd;
        String limitClause = " LIMIT " + pageSize + " OFFSET " + offset;

        String listType = claims.get("list-type") != null ?
                claims.get("list-type").toString() : "";
        System.out.println("List Type: " + listType);

        QueryData queryData;
        if (listType.equals("fulltext-search")) {
            queryData = fulltextSearchArgument(claims);
        } else if (listType.equals("search")) {
            queryData = searchArgument(claims);
        } else if (listType.equals("browse")) {
            queryData = browseArgument(claims);
        } else {
            queryData = new QueryData("", new ArrayList<>());
        }

        try (Connection conn = dataSource.getConnection()) {
            int totalMovies = 0;

            String countQuery = COUNT_QUERY_1 + queryData.sqlClause;
            try (PreparedStatement countStatement = conn.prepareStatement(countQuery)) {
                for (int i = 0; i < queryData.parameters.size(); i++) {
                    setParameter(countStatement, i + 1, queryData.parameters.get(i));
                }

                ResultSet rsCount = countStatement.executeQuery();
                if (rsCount.next()) {
                    totalMovies = rsCount.getInt("total");
                }
                System.out.println("Total Movies: " + totalMovies);
            }

            String movieQuery = MOVIE_QUERY_1 + queryData.sqlClause + orderByClause + limitClause;
            System.out.println("Movie Query: " + movieQuery);

            try (PreparedStatement movieStatement = conn.prepareStatement(movieQuery);
                 PreparedStatement genreStatement = conn.prepareStatement(GENRE_QUERY);
                 PreparedStatement starStatement = conn.prepareStatement(STAR_QUERY)) {

                for (int i = 0; i < queryData.parameters.size(); i++) {
                    setParameter(movieStatement, i + 1, queryData.parameters.get(i));
                }

                ResultSet rsMovie = movieStatement.executeQuery();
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
            e.printStackTrace();
            UtilityFunctions.reportError(e, request, response);
        }
    }

    private void setParameter(PreparedStatement stmt, int index, Object value) throws SQLException {
        if (value instanceof String) {
            stmt.setString(index, (String) value);
        } else if (value instanceof Integer) {
            stmt.setInt(index, (Integer) value);
        } else if (value instanceof Float) {
            stmt.setFloat(index, (Float) value);
        } else if (value instanceof Double) {
            stmt.setDouble(index, (Double) value);
        } else {
            stmt.setObject(index, value);
        }
    }
}