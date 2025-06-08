package movies;// Code adopted from Project 2 CS122B Project 2 IndexServlet Example.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import common.JwtUtil;
import io.jsonwebtoken.Claims;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

import movies.utility.UtilityFunctions;

@WebServlet(name = "ShoppingCartServlet", urlPatterns = "/api/shopping-cart")
public class ShoppingCartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DataSource dataSource;
    private Gson gson = new Gson();

    public void init() {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private HashMap<String, CartItem> getCartItemsFromJWT(HttpServletRequest request) {
        String jwtToken = JwtUtil.getCookieValue(request, "jwtToken");
        if (jwtToken != null) {
            Claims claims = JwtUtil.validateToken(jwtToken);
            if (claims != null && claims.get("cartItems") != null) {
                String cartItemsJson = (String) claims.get("cartItems");
                Type type = new TypeToken<HashMap<String, CartItem>>(){}.getType();
                return gson.fromJson(cartItemsJson, type);
            }
        }
        return new HashMap<>();
    }

    private void updateCartItemsInJWT(HttpServletRequest request, HttpServletResponse response,
                                      HashMap<String, CartItem> cartItems, Double totalPrice) {
        String jwtToken = JwtUtil.getCookieValue(request, "jwtToken");
        Claims claims = null;

        if (jwtToken != null) {
            claims = JwtUtil.validateToken(jwtToken);
        }

        Map<String, Object> newClaims = new HashMap<>();
        if (claims != null) {
            claims.forEach((key, value) -> {
                if (!key.equals("exp") && !key.equals("iat") && !key.equals("sub")) {
                    newClaims.put(key, value);
                }
            });
        }

        newClaims.put("cartItems", gson.toJson(cartItems));
        if (totalPrice != null) {
            newClaims.put("totalPrice", totalPrice);
        }

        String subject = (claims != null && claims.getSubject() != null) ? claims.getSubject() : "anonymous";
        String newJwtToken = JwtUtil.generateToken(subject, newClaims);

        JwtUtil.updateJwtCookie(request, response, newJwtToken);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        HashMap<String, CartItem> cartItems = getCartItemsFromJWT(request);

        JsonObject responseJsonObject = new JsonObject();
        JsonArray cartItemsJsonArray = new JsonArray();
        double totalPrice = 0.0;

        try (Connection conn = dataSource.getConnection()) {
            for (Map.Entry<String, CartItem> entry : cartItems.entrySet()) {
                String movieId = entry.getKey();
                CartItem item = entry.getValue();

                String query =
                        "SELECT title " +
                                "FROM movies " +
                                "WHERE id = ?";

                try (PreparedStatement statement = conn.prepareStatement(query)) {
                    statement.setString(1, movieId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            String title = rs.getString("title");
                            double price = 9.99;

                            JsonObject cartItemJson = new JsonObject();
                            cartItemJson.addProperty("movieId", movieId);
                            cartItemJson.addProperty("title", title);
                            cartItemJson.addProperty("price", price);
                            cartItemJson.addProperty("quantity", item.getQuantity());
                            cartItemJson.addProperty("subtotal", price * item.getQuantity());

                            cartItemsJsonArray.add(cartItemJson);
                            totalPrice += price * item.getQuantity();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("status", "error");
            errorResponse.addProperty("message", "Database error: " + e.getMessage());
            response.getWriter().write(errorResponse.toString());
            return;
        }

        responseJsonObject.add("items", cartItemsJsonArray);
        responseJsonObject.addProperty("totalPrice", totalPrice);

        updateCartItemsInJWT(request, response, cartItems, totalPrice);

        UtilityFunctions.reportSuccess(responseJsonObject, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        String action = request.getParameter("action");
        String movieId = request.getParameter("movieId");

        if (action == null || movieId == null) {
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("status", "error");
            errorResponse.addProperty("message", "Missing required parameters: action and/or movieId");
            response.getWriter().write(errorResponse.toString());
            return;
        }

        HashMap<String, CartItem> cartItems = getCartItemsFromJWT(request);
        JsonObject responseJsonObject = new JsonObject();

        try {
            switch (action) {
                case "add":
                    addToCart(cartItems, movieId);
                    System.out.println("Movie added to cart!");
                    responseJsonObject.addProperty("status", "success");
                    responseJsonObject.addProperty("message", "Movie added to cart");
                    break;

                case "update":
                    String quantityStr = request.getParameter("quantity");
                    if (quantityStr == null) {
                        throw new IllegalArgumentException("Quantity parameter is required for update action");
                    }
                    int quantity = Integer.parseInt(quantityStr);
                    updateCartItem(cartItems, movieId, quantity);
                    responseJsonObject.addProperty("status", "success");
                    responseJsonObject.addProperty("message", "Cart updated");
                    break;

                case "remove":
                    removeFromCart(cartItems, movieId);
                    responseJsonObject.addProperty("status", "success");
                    responseJsonObject.addProperty("message", "Item removed from cart");
                    break;

                default:
                    responseJsonObject.addProperty("status", "error");
                    responseJsonObject.addProperty("message", "Invalid action: " + action);
            }
        } catch (NumberFormatException e) {
            responseJsonObject.addProperty("status", "error");
            responseJsonObject.addProperty("message", "Invalid quantity format");
            e.printStackTrace();
        } catch (Exception e) {
            responseJsonObject.addProperty("status", "error");
            responseJsonObject.addProperty("message", "Error processing request: " + e.getMessage());
            e.printStackTrace();
        }

        updateCartItemsInJWT(request, response, cartItems, null);

        response.getWriter().write(responseJsonObject.toString());
    }

    private void addToCart(HashMap<String, CartItem> cartItems, String movieId) {
        if (cartItems.containsKey(movieId)) {
            CartItem item = cartItems.get(movieId);
            item.incrementQuantity();
        } else {
            cartItems.put(movieId, new CartItem(movieId, 1));
        }
    }

    private void updateCartItem(HashMap<String, CartItem> cartItems, String movieId, int quantity) {
        if (quantity <= 0) {
            cartItems.remove(movieId);
        } else {
            CartItem item = cartItems.getOrDefault(movieId, new CartItem(movieId, 0));
            item.setQuantity(quantity);
            cartItems.put(movieId, item);
        }
    }

    private void removeFromCart(HashMap<String, CartItem> cartItems, String movieId) {
        cartItems.remove(movieId);
    }

    public static class CartItem {
        private String movieId;
        private int quantity;

        public CartItem(String movieId, int quantity) {
            this.movieId = movieId;
            this.quantity = quantity;
        }

        public String getMovieId() {
            return movieId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public void incrementQuantity() {
            this.quantity++;
        }

        public void decrementQuantity() {
            if (this.quantity > 0) {
                this.quantity--;
            }
        }
    }
}
