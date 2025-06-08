package common;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@WebFilter(
        filterName = "EmployeeLoginFilter",
        urlPatterns = { "/_dashboard/*" }
)
public class EmployeeLoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        System.out.println("EmployeeLoginFilter: " + uri);

        boolean found = false;
        boolean nextSub = false;
        StringBuilder baseURL = new StringBuilder();
        StringBuilder nextURL = new StringBuilder();
        for (char c : uri.toCharArray()) {
            if (nextSub && c != '/') {
                nextURL.append(c);
                continue;
            }
            else if (nextSub) {
                break;
            }
            else if ((c == '/') && found) {
                nextSub = true;
                continue;
            }
            else if (c == '/') {
                found = true;
            }
            baseURL.append(c);
        }
        System.out.println("baseURL: " + baseURL);
        System.out.println("nextURL: " + nextURL);

        if (this.isUrlAllowedWithoutLogin(uri)) {
            chain.doFilter(request, response);
            return;
        }

        String token = JwtUtil.getCookieValue(httpRequest, "jwtToken");
        Claims claims = JwtUtil.validateToken(token);

        if (claims != null) {
            httpRequest.setAttribute("claims", claims);

            String userType = claims.get("userType", String.class);
            if ("user".equals(userType)) {
                httpRequest.setAttribute("user", claims.getSubject());
            } else if ("employee".equals(userType)) {
                httpRequest.setAttribute("employee", claims.getSubject());
            }

            chain.doFilter(request, response);
        } else {
            if (nextURL.toString().equals("_dashboard"))
                httpResponse.sendRedirect(baseURL.toString() + "/_dashboard/employee_login.html");
            else
                httpResponse.sendRedirect(baseURL.toString() + "/login.html");
        }
    }

    private boolean isUrlAllowedWithoutLogin(String requestURI) {
        return allowedURIs.stream().anyMatch(requestURI.toLowerCase()::endsWith);
    }

    @Override
    public void init(FilterConfig fConfig) {
        allowedURIs.add("/_dashboard/employee_login.html");
        allowedURIs.add("/_dashboard/employee_login.js");
        allowedURIs.add("/_dashboard/api/login");
        allowedURIs.add("/_dashboard/api/employeeLogout");
        allowedURIs.add("fabflix.css");
        allowedURIs.add("fabflix.png");
    }

    @Override
    public void destroy() {
        // ignored.
    }
}