import com.google.gson.JsonObject;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import utility.UtilityFunctions;
import java.io.IOException;

@WebServlet(name = "SetSessionStateServlet", urlPatterns = "/api/set-session-state")
public class SetSessionStateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();

        try {
            int pageSize = Integer.parseInt(request.getParameter("pageSize")
                    != null ? request.getParameter("pageSize") : "10");
            int page = Integer.parseInt(request.getParameter("page")
                    != null ? request.getParameter("page") : "1");

            String primary = request.getParameter("primary") != null ?
                    request.getParameter("primary") : "rating";
            String secondary = request.getParameter("secondary") != null ?
                    request.getParameter("secondary") : "title";
            String primaryOrd = request.getParameter("primaryOrd") != null ?
                    request.getParameter("primaryOrd") : "DESC";
            String secondaryOrd = request.getParameter("secondaryOrd") != null ?
                    request.getParameter("secondaryOrd") : "ASC";

            session.setAttribute("currentPage", page);
            session.setAttribute("pageSize", pageSize);
            session.setAttribute("primaryField", primary);
            session.setAttribute("secondaryField", secondary);
            session.setAttribute("primaryOrd", primaryOrd);
            session.setAttribute("secondaryOrd", secondaryOrd);
            response.setStatus(HttpServletResponse.SC_OK);
            System.out.println("Success");


        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
