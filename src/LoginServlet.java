// Code adopted from CS 122B Login Example.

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

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private void generateResponse(HttpServletResponse response, JsonObject responseJsonObject, String status, String message) throws IOException {
        responseJsonObject.addProperty("status", status);
        responseJsonObject.addProperty("message", message);
        try (PrintWriter out = response.getWriter()) {
            out.write(responseJsonObject.toString());
        }
    }

    private void loginSuccess(HttpServletRequest request, HttpServletResponse response, JsonObject responseJsonObject, String email) throws IOException {
        request.getSession().setAttribute("user", new User(email));
        generateResponse(response, responseJsonObject, "success", "success");
    }

    private void loginFail(HttpServletRequest request, HttpServletResponse response, JsonObject responseJsonObject, String error) throws IOException {
        request.getServletContext().log("Login failed");
        generateResponse(response, responseJsonObject, "fail", error);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        JsonObject responseJsonObject = new JsonObject();
        String customerQuery = "SELECT password FROM customers WHERE email = ?";
        // Search this email in the customers database.
        try (Connection conn = dataSource.getConnection(); PreparedStatement customerStmt = conn.prepareStatement(customerQuery)) {
            customerStmt.setString(1, email);
            try (ResultSet rs = customerStmt.executeQuery()) {
                // Email is not present in the database.
                if (!rs.next()) {
                    loginFail(request, response, responseJsonObject, "Invalid email: " + email);
                    return;
                }
                // Check that at least one of the passwords for this email matches the given password.
                do {
                    String fetchedPassword = rs.getString("password");
                    // Passwords do not match. Move on to the next one.
                    if (!fetchedPassword.equals(password))
                        continue;

                    // Matching password! Allow this user inside.
                    loginSuccess(request, response, responseJsonObject, email);
                    return;
                } while (rs.next());

                // None of the passwords match. Invalid password.
                loginFail(request, response, responseJsonObject, "Incorrect password!");
            }
        }
        // If anything else fails for whatever reason.
        catch (Exception e) {
            loginFail(request, response, responseJsonObject, "Unexpected error!");
        }
    }
}