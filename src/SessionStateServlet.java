import com.google.gson.JsonObject;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import utility.UtilityFunctions;
import java.io.IOException;

@WebServlet(name = "SessionStateServlet", urlPatterns = "/api/get-session-state")
public class SessionStateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        JsonObject sessionData = new JsonObject();

        if (session.getAttribute("currentPage") != null)
            sessionData.addProperty("currentPage", Integer.parseInt(session.getAttribute("currentPage").toString()));

        if (session.getAttribute("pageSize") != null)
            sessionData.addProperty("pageSize", Integer.parseInt(session.getAttribute("pageSize").toString()));

        if (session.getAttribute("primaryField") != null)
            sessionData.addProperty("primaryField", session.getAttribute("primaryField").toString());

        if (session.getAttribute("secondaryField") != null)
            sessionData.addProperty("secondaryField", session.getAttribute("secondaryField").toString());

        if (session.getAttribute("primaryOrd") != null)
            sessionData.addProperty("primaryOrder", session.getAttribute("primaryOrd").toString());

        if (session.getAttribute("secondaryOrd") != null)
            sessionData.addProperty("secondaryOrder", session.getAttribute("secondaryOrd").toString());

        if (session.getAttribute("genre") != null && !session.getAttribute("genre").toString().isEmpty())
            sessionData.addProperty("currentGenre", session.getAttribute("genre").toString());

        UtilityFunctions.reportSuccess(sessionData, response);
    }
}