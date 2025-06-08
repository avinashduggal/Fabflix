package movies;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import common.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import movies.utility.UtilityFunctions;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "SaleConfirmationServlet", urlPatterns = "/api/confirmation")
public class SaleConfirmationServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private DataSource dataSource;
    private Gson gson = new Gson();

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        String token = JwtUtil.getCookieValue(request, "jwtToken");
        if (token == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Claims claims = JwtUtil.validateToken(token);
        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        HashMap<String, ShoppingCartServlet.CartItem> saleItems = null;
        if (claims.get("saleItems") != null) {
            Type type = new TypeToken<HashMap<String, ShoppingCartServlet.CartItem>>(){}.getType();
            saleItems = gson.fromJson(claims.get("saleItems").toString(), type);
        }

        String saleId = claims.get("saleId") != null ? claims.get("saleId").toString() : null;
        Double salePrice = claims.get("salePrice") != null ?
                Double.parseDouble(claims.get("salePrice").toString()) : 0.0;

        if (saleItems == null) {
            UtilityFunctions.reportError(new Exception("There doesn't seem to be any previous sale here..."), request, response);
            return;
        }

        JsonObject responseJsonObject = new JsonObject();
        JsonArray saleItemsJsonArray = new JsonArray();
        try (Connection conn = dataSource.getConnection()) {
            for (Map.Entry<String, ShoppingCartServlet.CartItem> entry : saleItems.entrySet()) {
                String movieId = entry.getKey();
                ShoppingCartServlet.CartItem item = entry.getValue();

                String query =
                        "SELECT title " +
                                "FROM movies " +
                                "WHERE id = ?";

                try (PreparedStatement statement = conn.prepareStatement(query)) {
                    statement.setString(1, movieId);
                    try(ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            String title = rs.getString("title");
                            double price = 9.99;

                            JsonObject saleItemJson = new JsonObject();
                            saleItemJson.addProperty("movieId", movieId);
                            saleItemJson.addProperty("title", title);
                            saleItemJson.addProperty("price", price);
                            saleItemJson.addProperty("quantity", item.getQuantity());
                            saleItemJson.addProperty("subtotal", price * item.getQuantity());

                            saleItemsJsonArray.add(saleItemJson);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("status", "error");
            errorResponse.addProperty("message", "Database error: " + e.getMessage());
            response.getWriter().write(errorResponse.toString());
            System.out.println(errorResponse.toString());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        responseJsonObject.add("saleItems", saleItemsJsonArray);
        responseJsonObject.addProperty("salePrice", salePrice);
        responseJsonObject.addProperty("saleId", saleId);
        System.out.println(responseJsonObject.toString());
        UtilityFunctions.reportSuccess(responseJsonObject, response);
    }
}