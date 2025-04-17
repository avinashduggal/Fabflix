// Code adopted from CS 122B Login Example.

import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.PrintWriter;


@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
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
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        JsonObject responseJsonObject = new JsonObject();
        try (PrintWriter out = response.getWriter()) {
            // Search this email in the customers database.
            try (Connection conn = dataSource.getConnection()) {
                String customerQuery = "SELECT password FROM customers WHERE email = ?";
                try (PreparedStatement customerStmt = conn.prepareStatement(customerQuery)) {
                    customerStmt.setString(1, email);
                    try (ResultSet rs = customerStmt.executeQuery()) {
                        // Email not found in the customers database.
                        if (!rs.next()) {
                            responseJsonObject.addProperty("status", "fail");
                            request.getServletContext().log("Login failed");
                            responseJsonObject.addProperty("message", "Email " + email + " is invalid!");
                            out.write(responseJsonObject.toString());
                            return;
                        }
                        // Check that at least one of the passwords for this email matches the given password.
                        do {
                            String fetchedPassword = rs.getString("password");
                            // Passwords do not match. Move on to the next one.
                            if (!fetchedPassword.equals(password)) {
                                continue;
                            }
                            // Matching password! Allow this user inside.
                            request.getSession().setAttribute("user", new User(email));

                            responseJsonObject.addProperty("status", "success");
                            responseJsonObject.addProperty("message", "success");
                            out.write(responseJsonObject.toString());
                            return;
                        } while (rs.next());

                        // None of the passwords match. Invalid password.
                        responseJsonObject.addProperty("status", "fail");
                        request.getServletContext().log("Login failed");
                        responseJsonObject.addProperty("message", "Incorrect password!");
                        out.write(responseJsonObject.toString());
                    }
                }
            }
            catch (Exception e) {
                responseJsonObject.addProperty("status", "fail");
                request.getServletContext().log("Login failed");
                responseJsonObject.addProperty("message", "Unexpected error when fetching from the database!");
                out.write(responseJsonObject.toString());
            }
        }
    }
}
