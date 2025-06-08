package movies;

import com.google.gson.JsonObject;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import movies.utility.UtilityFunctions;

import java.io.IOException;

@WebServlet(name = "ClearSessionStateServlet", urlPatterns = "/api/clear-session-state")
public class ClearSessionStateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String[] KEYS = {
            "list-type",
            "genre", "title-character",
            "currentPage", "pageSize",
            "primaryField", "secondaryField",
            "primaryOrd", "secondaryOrd"
    };

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        HttpSession session = req.getSession(false);
        if (session != null) {
            for (String key : KEYS) {
                session.removeAttribute(key);
            }
        }

        JsonObject result = new JsonObject();
        UtilityFunctions.reportSuccess(result, resp);
    }
}
