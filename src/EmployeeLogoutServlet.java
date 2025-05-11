import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "EmployeeLogoutServlet", urlPatterns = "/_dashboard/api/employeeLogout")
public class EmployeeLogoutServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        HttpSession session = request.getSession();
        session.removeAttribute("employee");
        JsonObject responseJsonObject = new JsonObject();
        responseJsonObject.addProperty("status", "success");
        PrintWriter out = response.getWriter();
        out.write(responseJsonObject.toString());
    }
}