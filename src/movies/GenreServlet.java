package movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import movies.utility.UtilityFunctions;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "GenreServlet", urlPatterns = "/api/genres")
public class GenreServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String GENRE_QUERY = "SELECT id, name FROM genres ORDER BY name ASC;";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        JsonArray genres = new JsonArray();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement genreStatement = conn.prepareStatement(GENRE_QUERY);
             ResultSet rsGenre = genreStatement.executeQuery()) {
            while (rsGenre.next()) {
                JsonObject genreObj = new JsonObject();
                genreObj.addProperty("id", rsGenre.getString("id"));
                genreObj.addProperty("name", rsGenre.getString("name"));
                genres.add(genreObj);
            }
            UtilityFunctions.reportSuccess(genres, response);
        } catch (Exception e) {
            UtilityFunctions.reportError(e, request, response);
        }
        response.setStatus(HttpServletResponse.SC_OK);
    }
}