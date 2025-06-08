package login;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.google.gson.JsonObject;

@WebServlet(name = "EmployeeLogoutServlet", urlPatterns = "/_dashboard/api/employeeLogout")
public class EmployeeLogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        Cookie cookie = new Cookie("jwtToken", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        response.setContentType("application/json");
        JsonObject responseJsonObject = new JsonObject();
        responseJsonObject.addProperty("status", "success");
        response.getWriter().write(responseJsonObject.toString());
    }
}