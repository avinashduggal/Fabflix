package common;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@WebFilter(filterName = "LoginFilter", urlPatterns = "/*")
public class LoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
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

    public void init(FilterConfig fConfig) {
        allowedURIs.add("login.html");
        allowedURIs.add("login.js");
        allowedURIs.add("api/login");
        allowedURIs.add("api/logout");
        allowedURIs.add("_dashboard/");
        allowedURIs.add("_dashboard/employee_login.html");
        allowedURIs.add("_dashboard/employee_login.js");
        allowedURIs.add("api/_dashboard");
        allowedURIs.add("fabflix.css");
        allowedURIs.add("fabflix.png");
    }

    public void destroy() {
        // ignored.
    }
}