// Code adopted from CS 122B Login Example, customized for employees.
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.jasypt.util.password.StrongPasswordEncryptor;

@WebServlet(name = "EmployeeLoginServlet", urlPatterns = "/_dashboard/api/login")
public class EmployeeLoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String EMPLOYEE_QUERY =
            "SELECT password, fullname " +
            "FROM employees " +
            "WHERE email = ?";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private void generateResponse(HttpServletResponse response, JsonObject responseJsonObject,
                                  String status, String message) throws IOException {
        responseJsonObject.addProperty("status", status);
        responseJsonObject.addProperty("message", message);
        try (PrintWriter out = response.getWriter()) {
            out.write(responseJsonObject.toString());
        }
    }

    private void loginSuccess(HttpServletRequest request, HttpServletResponse response,
                              JsonObject responseJsonObject, String email, String fullName) throws IOException {
        String subject = email;
        Map<String, Object> claims = new HashMap<>();
        claims.put("userType", "employee");
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        claims.put("loginTime", dateFormat.format(new Date()));
        String token = JwtUtil.generateToken(subject, claims);
        JwtUtil.updateJwtCookie(request, response, token);
        generateResponse(response, responseJsonObject, "success", "success");
    }

    private void loginFail(HttpServletRequest request, HttpServletResponse response,
                           JsonObject responseJsonObject, String error) throws IOException {
        request.getServletContext().log("Employee login failed");
        generateResponse(response, responseJsonObject, "fail", error);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");

        System.out.println("gRecaptchaResponse=" + gRecaptchaResponse);

        JsonObject responseJsonObject = new JsonObject();
        // Verify reCAPTCHA
        if (!RecaptchaVerifyUtils.verify(gRecaptchaResponse)) {
            loginFail(request, response, responseJsonObject, "ReCAPTCHA Verification Failed");
            return;
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement empStmt = conn.prepareStatement(EMPLOYEE_QUERY)) {

            empStmt.setString(1, email);
            try (ResultSet rs = empStmt.executeQuery()) {
                if (!rs.next()) {
                    loginFail(request, response, responseJsonObject, "Invalid email: " + email);
                    return;
                }

                StrongPasswordEncryptor passwordEncryptor = new StrongPasswordEncryptor();
                String hashed = rs.getString("password");
                String fullName = rs.getString("fullname");
                if (passwordEncryptor.checkPassword(password, hashed)) {
                    loginSuccess(request, response, responseJsonObject, email, fullName);
                    return;
                }

                loginFail(request, response, responseJsonObject, "Incorrect password!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            loginFail(request, response, responseJsonObject, "Unexpected error!");
        }
    }
}
