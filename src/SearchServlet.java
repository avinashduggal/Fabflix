// Code adapted from CS122B Project 2 Login Example.

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "SearchServlet", urlPatterns = "/api/search")
public class SearchServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] FIELDS = {"title", "year", "director", "star"};

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        for (String field : FIELDS)
            session.setAttribute(field, request.getParameter(field));
        session.setAttribute("list-type", "search");
        session.setAttribute("currentPage", 1);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}
