// Code adopted from CS 122B Login Example.
package login;

import com.google.gson.JsonObject;
import common.JwtUtil;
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
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.jasypt.util.password.StrongPasswordEncryptor;

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String CUSTOMER_QUERY = "SELECT password FROM customers WHERE email = ?";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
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
        String subject = email;
        Map<String, Object> claims = new HashMap<>();
        claims.put("userType", "user");
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        claims.put("loginTime", dateFormat.format(new Date()));
        String token = JwtUtil.generateToken(subject, claims);
        JwtUtil.updateJwtCookie(request, response, token);
        generateResponse(response, responseJsonObject, "success", "success");
    }

    private void loginFail(HttpServletRequest request, HttpServletResponse response, JsonObject responseJsonObject, String error) throws IOException {
        request.getServletContext().log("Login failed");
        generateResponse(response, responseJsonObject, "fail", error);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        System.out.println("Attempting a login...");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        JsonObject responseJsonObject = new JsonObject();

        try (Connection conn = dataSource.getConnection(); PreparedStatement customerStmt = conn.prepareStatement(CUSTOMER_QUERY)) {
            customerStmt.setString(1, email);
            try (ResultSet rsPassword = customerStmt.executeQuery()) {
                // Invalid Email.
                if (!rsPassword.next()) {
                    System.out.println("Email is invalid!");
                    loginFail(request, response, responseJsonObject, "Invalid email: " + email);
                    return;
                }

                StrongPasswordEncryptor passwordEncryptor = new StrongPasswordEncryptor();
                do {
                    if (!passwordEncryptor.checkPassword(password, rsPassword.getString("password")))
                        continue;
                    System.out.println("Login successful!");
                    loginSuccess(request, response, responseJsonObject, email);
                    return;
                } while (rsPassword.next());
                System.out.println("Password is incorrect!");
                loginFail(request, response, responseJsonObject, "Incorrect password!");
            }
        }
        catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            loginFail(request, response, responseJsonObject, sw.toString());
        }
    }
}
