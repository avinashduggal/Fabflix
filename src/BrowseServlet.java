import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "BrowseServlet", urlPatterns = "/api/browse")
public class BrowseServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String type = request.getParameter("type");
        HttpSession session = request.getSession();
        session.setAttribute("list-type", "browse");
        if (type.equals("genre")) {
            String genreIndex = request.getParameter("genreIndex");
            System.out.println(genreIndex);
            session.setAttribute("genre", genreIndex);
            session.setAttribute("title-character", "");
        } else {
            String titleChar = request.getParameter("titleCharacter");
            session.setAttribute("genre", "");
            session.setAttribute("title-character", titleChar);
        }
        session.setAttribute("currentPage", 1);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}
