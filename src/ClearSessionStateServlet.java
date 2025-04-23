import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
        HttpSession session = req.getSession(false);
        if (session != null) {
            for (String key : KEYS) {
                session.removeAttribute(key);
            }
        }
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
