package movies;// Code adapted from CS122B Project 4 autocomplete Example.

import common.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "SearchServlet", urlPatterns = "/api/search")
public class SearchServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String[] FIELDS = {"title", "year", "director", "star"};

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String jwtToken = JwtUtil.getCookieValue(request, "jwtToken");
        Claims claims = null;

        if (jwtToken != null) {
            claims = JwtUtil.validateToken(jwtToken);
        }

        Map<String, Object> newClaims = new HashMap<>();
        if (claims != null) {
            claims.forEach((key, value) -> {
                if (!key.equals("exp") && !key.equals("iat") && !key.equals("sub")) {
                    newClaims.put(key, value);
                }
            });
        }

        String query = request.getParameter("query");
        if (query != null && !query.trim().isEmpty()) {
            newClaims.put("query", query.trim());
            newClaims.put("list-type", "fulltext-search");
            System.out.println("Full-text search query: " + query);
        } else {
            for (String field : FIELDS) {
                String value = request.getParameter(field);
                newClaims.put(field, value != null ? value : "");
            }
            newClaims.put("list-type", "search");
            System.out.println("Advanced search mode");
        }

        newClaims.put("currentPage", 1);

        String subject = (claims != null && claims.getSubject() != null) ? claims.getSubject() : "anonymous";
        String newJwtToken = JwtUtil.generateToken(subject, newClaims);

        JwtUtil.updateJwtCookie(request, response, newJwtToken);

        response.setStatus(HttpServletResponse.SC_OK);
    }
}