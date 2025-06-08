package movies;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "AddMovieServlet", urlPatterns = "/_dashboard/api/addMovie")
public class AddMovieServlet extends HttpServlet {
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/masterdb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        JsonObject responseJsonObject = new JsonObject();

        try (Connection conn = dataSource.getConnection()) {
            String title = request.getParameter("title");
            String yearStr = request.getParameter("year");
            String director = request.getParameter("director");
            String starName = request.getParameter("star_name");
            String starBirthYearStr = request.getParameter("star_birth_year");
            String genreName = request.getParameter("genre_name");

            if (title == null || title.trim().isEmpty() ||
                    yearStr == null || yearStr.trim().isEmpty() ||
                    director == null || director.trim().isEmpty() ||
                    starName == null || starName.trim().isEmpty() ||
                    genreName == null || genreName.trim().isEmpty()) {

                responseJsonObject.addProperty("status", "error");
                responseJsonObject.addProperty("message", "Missing required parameters");
                out.write(responseJsonObject.toString());
                return;
            }

            int year;
            Integer starBirthYear = null;

            try {
                year = Integer.parseInt(yearStr);

                if (year < 1900 || year > 2099) {
                    responseJsonObject.addProperty("status", "error");
                    responseJsonObject.addProperty("message", "Year must be between 1900 and 2099");
                    out.write(responseJsonObject.toString());
                    return;
                }
            } catch (NumberFormatException e) {
                responseJsonObject.addProperty("status", "error");
                responseJsonObject.addProperty("message", "Invalid year format");
                out.write(responseJsonObject.toString());
                return;
            }

            if (starBirthYearStr != null && !starBirthYearStr.trim().isEmpty()) {
                try {
                    starBirthYear = Integer.parseInt(starBirthYearStr);

                    if (starBirthYear < 1800 || starBirthYear > 2099) {
                        responseJsonObject.addProperty("status", "error");
                        responseJsonObject.addProperty("message", "Star birth year must be between 1800 and 2099");
                        out.write(responseJsonObject.toString());
                        return;
                    }
                } catch (NumberFormatException e) {
                    responseJsonObject.addProperty("status", "error");
                    responseJsonObject.addProperty("message", "Invalid birth year format");
                    out.write(responseJsonObject.toString());
                    return;
                }
            }

            String checkMovieQuery = "SELECT COUNT(*) AS count FROM movies WHERE title = ? AND year = ? AND director = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkMovieQuery)) {
                checkStmt.setString(1, title);
                checkStmt.setInt(2, year);
                checkStmt.setString(3, director);

                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt("count") > 0) {
                    responseJsonObject.addProperty("status", "error");
                    responseJsonObject.addProperty("message", "Movie already exists");
                    out.write(responseJsonObject.toString());
                    return;
                }
            }

            try (CallableStatement cs = conn.prepareCall("{CALL add_movie(?,?,?,?,?,?)}")) {
                cs.setString(1, title);
                cs.setInt   (2, year);
                cs.setString(3, director);
                cs.setString(4, starName);
                if (starBirthYear != null) cs.setInt(5, starBirthYear);
                else                        cs.setNull(5, Types.INTEGER);
                cs.setString(6, genreName);

                boolean hasResults = cs.execute();
                List<String> logs = new ArrayList<>();
                String movieId = null;

                while (true) {
                    if (hasResults) {
                        try (ResultSet rs = cs.getResultSet()) {
                            while (rs.next()) {
                                ResultSetMetaData metaData = rs.getMetaData();
                                int columnCount = metaData.getColumnCount();

                                for (int i = 1; i <= columnCount; i++) {
                                    String columnName = metaData.getColumnName(i);
                                    if ("status_msg".equals(columnName)) {
                                        logs.add(rs.getString("status_msg"));
                                    } else if ("new_movie_id".equals(columnName)) {
                                        movieId = rs.getString("new_movie_id");
                                    }
                                }
                            }
                        }
                    }

                    hasResults = cs.getMoreResults();
                    if (!hasResults && cs.getUpdateCount() == -1) {
                        break;
                    }
                }

                responseJsonObject.addProperty("status", "success");
                if (movieId != null) {
                    responseJsonObject.addProperty("movieId", movieId);
                }
                responseJsonObject.add("logs", new Gson().toJsonTree(logs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            responseJsonObject.addProperty("status", "error");
            responseJsonObject.addProperty("message", "Database error: " + e.getMessage());
        }

        out.write(responseJsonObject.toString());
        out.close();
    }
}