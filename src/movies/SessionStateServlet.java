package movies;// Code adopted from the CS 122B SessionServlet example.

import com.google.gson.JsonObject;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import movies.utility.UtilityFunctions;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "SessionStateServlet", urlPatterns = "/api/get-session-state")
public class SessionStateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final Map<String, String> ATTRIBUTES = new LinkedHashMap<>();
    static {
        ATTRIBUTES.put("currentPage",   "currentPage");
        ATTRIBUTES.put("pageSize",      "pageSize");
        ATTRIBUTES.put("primaryField",  "primaryField");
        ATTRIBUTES.put("secondaryField","secondaryField");
        ATTRIBUTES.put("primaryOrd",    "primaryOrder");
        ATTRIBUTES.put("secondaryOrd",  "secondaryOrder");
        ATTRIBUTES.put("genre",         "currentGenre");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        HttpSession session = request.getSession(true);

        JsonObject sessionData = new JsonObject();

        for (Map.Entry<String, String> entry : ATTRIBUTES.entrySet()) {
            String attrKey  = entry.getKey();
            String jsonKey  = entry.getValue();
            Object  raw     = session.getAttribute(attrKey);

            if (raw == null) {
                continue;
            }

            String value = raw.toString();
            if ("genre".equals(attrKey) && value.isEmpty()) {
                continue;
            }

            if ("currentPage".equals(attrKey) || "pageSize".equals(attrKey)) {
                try {
                    sessionData.addProperty(jsonKey, Integer.parseInt(value));
                } catch (NumberFormatException nfe) {
                }
            } else {
                sessionData.addProperty(jsonKey, value);
            }
        }

        UtilityFunctions.reportSuccess(sessionData, response);
    }
}
