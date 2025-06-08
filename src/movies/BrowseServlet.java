package movies;

import common.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "BrowseServlet", urlPatterns = "/api/browse")
public class BrowseServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String type = request.getParameter("type");

        String existingToken = JwtUtil.getCookieValue(request, "jwtToken");
        if (existingToken == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Claims claims = JwtUtil.validateToken(existingToken);
        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Map<String, Object> newClaims = new HashMap<>();
        claims.forEach((key, value) -> newClaims.put(key, value));

        newClaims.put("list-type", "browse");
        if (type.equals("genre")) {
            String genreIndex = request.getParameter("genreIndex");
            System.out.println(genreIndex);
            newClaims.put("genre", genreIndex);
            newClaims.put("title-character", "");
        } else {
            String titleChar = request.getParameter("titleCharacter");
            newClaims.put("genre", "");
            newClaims.put("title-character", titleChar);
        }
        newClaims.put("currentPage", 1);

        String newToken = JwtUtil.generateToken(claims.getSubject(), newClaims);
        JwtUtil.updateJwtCookie(request, response, newToken);

        response.setStatus(HttpServletResponse.SC_OK);
    }
}