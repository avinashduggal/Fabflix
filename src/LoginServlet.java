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

    private void generateResponse(PrintWriter out, JsonObject responseJsonObject, String status, String message) {
        responseJsonObject.addProperty("status", status);
        responseJsonObject.addProperty("message", message);
        out.write(responseJsonObject.toString());
    }

    private void loginSuccess(HttpServletRequest request, PrintWriter out, JsonObject responseJsonObject, String email) {
        request.getSession().setAttribute("user", new User(email));
        generateResponse(out, responseJsonObject, "success", "success");
    }

    private void loginFail(HttpServletRequest request, PrintWriter out, JsonObject responseJsonObject, String error) {
        request.getServletContext().log("Login failed");
        generateResponse(out, responseJsonObject, "fail", error);
    }

    /**
     * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        JsonObject responseJsonObject = new JsonObject();
        try (PrintWriter out = response.getWriter()) {
            String customerQuery = "SELECT password FROM customers WHERE email = ?";
            // Search this email in the customers database.
            try (Connection conn = dataSource.getConnection(); PreparedStatement customerStmt = conn.prepareStatement(customerQuery)) {
                customerStmt.setString(1, email);
                try (ResultSet rs = customerStmt.executeQuery()) {
                    // Email is not present in the database.
                    if (!rs.next()) {
                        loginFail(request, out, responseJsonObject, "Invalid email: " + email);
                        return;
                    }
                    // Check that at least one of the passwords for this email matches the given password.
                    do {
                        String fetchedPassword = rs.getString("password");
                        // Passwords do not match. Move on to the next one.
                        if (!fetchedPassword.equals(password))
                            continue;

                        // Matching password! Allow this user inside.
                        loginSuccess(request, out, responseJsonObject, email);
                        return;
                    } while (rs.next());

                    // None of the passwords match. Invalid password.
                    loginFail(request, out, responseJsonObject, "Incorrect password!");
                }
            }
            // If anything else fails for whatever reason.
            catch (Exception e) {
                loginFail(request, out, responseJsonObject, "Unexpected error!");
            }
        }
    }
}