import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@WebFilter(
        filterName = "EmployeeLoginFilter",
        urlPatterns = { "/_dashboard.html", "/_dashboard.js", "/api/_dashboard", "/api/employeeLogout",
                "/dashboard.html", "/dashboard.js", "/api/insertStar", "/api/addMovie", "/api/metadata" }
)
public class EmployeeLoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest  httpRequest  = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        System.out.println("EmployeeLoginFilter: " + uri);

        if (isUrlAllowedWithoutLogin(uri)
                || httpRequest.getSession().getAttribute("employee") != null) {
            chain.doFilter(request, response);
        } else {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/_dashboard.html");
        }
    }

    private boolean isUrlAllowedWithoutLogin(String requestURI) {
        String lower = requestURI.toLowerCase();
        return allowedURIs.stream().anyMatch(lower::endsWith);
    }

    @Override
    public void init(FilterConfig fConfig) {
        allowedURIs.add("/_dashboard.html");
        allowedURIs.add("/_dashboard.js");
        allowedURIs.add("/api/_dashboard");
        allowedURIs.add("/api/employeeLogout");
        allowedURIs.add("fabflix.css");
        allowedURIs.add("fabflix.png");
    }

    @Override
    public void destroy() {
    }
}
