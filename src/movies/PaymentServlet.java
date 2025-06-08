package movies;// Code adopted from Project 2 CS122B Project 2 IndexServlet Example.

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
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "PaymentServlet", urlPatterns = "/api/payment")
public class PaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DataSource dataSource;
    private Gson gson = new Gson();

    public void init() {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/masterdb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String creditCardNumber = request.getParameter("creditCardNumber");
        String expirationDate = request.getParameter("expirationDate");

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

        HashMap<String, ShoppingCartServlet.CartItem> cartItems = null;
        if (claims.get("cartItems") != null) {
            Type type = new TypeToken<HashMap<String, ShoppingCartServlet.CartItem>>(){}.getType();
            cartItems = gson.fromJson(claims.get("cartItems").toString(), type);
        }

        if (cartItems == null || cartItems.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        try (Connection conn = dataSource.getConnection()) {
            boolean isValidCard = verifyCreditCard(conn, firstName, lastName, creditCardNumber, expirationDate);

            if (!isValidCard) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }

            String customerId = getCustomerId(conn, firstName, lastName);
            if (customerId == null) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }

            conn.setAutoCommit(false);

            try {
                String saleId = createSaleRecord(conn, cartItems, customerId);
                Double totalPrice = claims.get("totalPrice") != null ?
                        Double.parseDouble(claims.get("totalPrice").toString()) : 0.0;
                conn.commit();

                Map<String, Object> newClaims = new HashMap<>();
                claims.forEach((key, value) -> newClaims.put(key, value));
                newClaims.put("saleItems", gson.toJson(cartItems));
                newClaims.put("salePrice", totalPrice);
                newClaims.put("saleId", saleId);
                newClaims.remove("cartItems");
                newClaims.remove("totalPrice");

                String newToken = JwtUtil.generateToken(claims.getSubject(), newClaims);
                JwtUtil.updateJwtCookie(request, response, newToken);

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private boolean verifyCreditCard(Connection conn, String firstName, String lastName,
                                     String cardNumber, String expirationDate) throws SQLException {

        String query =
                "SELECT * " +
                        "FROM creditcards " +
                        "WHERE firstName = ? AND lastName = ? AND id = ? AND expiration = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, cardNumber);
            statement.setString(4, expirationDate);

            ResultSet rs = statement.executeQuery();
            return rs.next();
        }
    }

    private String getCustomerId(Connection conn, String firstName, String lastName) throws SQLException {
        String query =
                "SELECT id " +
                        "FROM customers " +
                        "WHERE firstName = ? AND lastName = ? LIMIT 1";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);

            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getString("id");
            }
            return null;
        }
    }

    private String createSaleRecord(Connection conn, HashMap<String, ShoppingCartServlet.CartItem> cartItems, String customerId) throws SQLException {
        String query = "INSERT INTO sales (customerId, movieId, quantity, saleDate) VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, customerId);
            statement.setTimestamp(4, new Timestamp(new Date().getTime()));
            for (ShoppingCartServlet.CartItem item : cartItems.values()) {
                statement.setString(2, item.getMovieId());
                statement.setInt(3, item.getQuantity());
                statement.executeUpdate();
            }

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                return rs.getString(1);
            }
            throw new SQLException("Failed to create sale record");
        }
    }

    private double addItemsToSale(Connection conn, String saleId,
                                  HashMap<String, ShoppingCartServlet.CartItem> cartItems) throws SQLException {
        String query = "INSERT INTO sales_items (saleId, movieId, quantity) VALUES (?, ?, ?)";
        double totalPrice = 0.0;

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            Map<String, Double> moviePrices = new HashMap<>();
            for (Map.Entry<String, ShoppingCartServlet.CartItem> entry : cartItems.entrySet()) {
                String movieId = entry.getKey();
                double price = getMoviePrice(conn, movieId);
                moviePrices.put(movieId, price);
            }

            for (Map.Entry<String, ShoppingCartServlet.CartItem> entry : cartItems.entrySet()) {
                String movieId = entry.getKey();
                int quantity = entry.getValue().getQuantity();
                double price = moviePrices.get(movieId);

                statement.setString(1, saleId);
                statement.setString(2, movieId);
                statement.setInt(3, quantity);
                statement.addBatch();

                totalPrice += price * quantity;
            }

            statement.executeBatch();
            return totalPrice;
        }
    }

    private double getMoviePrice(Connection conn, String movieId) throws SQLException {
        String query =
                "SELECT price " +
                        "FROM movies " +
                        "WHERE id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, movieId);

            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getDouble("price");
            }
            return 0.0;
        }
    }
}