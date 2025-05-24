// Code adapted from CS122B Project 4 autocomplete Example.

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

        String query = request.getParameter("query");
        if (query != null && !query.trim().isEmpty()) {
            session.setAttribute("query", query.trim());
            session.setAttribute("list-type", "fulltext-search");
            System.out.println("Full-text search query: " + query);
        } else {
            for (String field : FIELDS) {
                String value = request.getParameter(field);
                session.setAttribute(field, value != null ? value : "");
            }
            session.setAttribute("list-type", "search");
            System.out.println("Advanced search mode");
        }

        session.setAttribute("currentPage", 1);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}