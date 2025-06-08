package movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import common.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "MetadataServlet", urlPatterns = "/_dashboard/api/metadata")
public class MetadataServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slavedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject result = new JsonObject();

        String token = JwtUtil.getCookieValue(request, "jwtToken");
        if (token == null) {
            result.addProperty("status", "fail");
            result.addProperty("message", "Authentication required");
            out.write(result.toString());
            return;
        }

        Claims claims = JwtUtil.validateToken(token);
        if (claims == null || !"employee".equals(claims.get("userType"))) {
            result.addProperty("status", "fail");
            result.addProperty("message", "Authentication required");
            out.write(result.toString());
            return;
        }

        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();

            JsonArray tablesArray = new JsonArray();
            List<String> tableNames = new ArrayList<>();

            try (ResultSet tables = metaData.getTables("moviedb", null, "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    tableNames.add(tableName);
                }
            }

            for (String tableName : tableNames) {
                JsonObject tableObj = new JsonObject();
                tableObj.addProperty("tableName", tableName);
                System.out.println(tableName);
                JsonArray columnsArray = new JsonArray();
                try (ResultSet columns = metaData.getColumns("moviedb", null, tableName, null)) {
                    while (columns.next()) {
                        System.out.println(columns.getString("COLUMN_NAME"));
                        JsonObject columnObj = new JsonObject();
                        columnObj.addProperty("columnName", columns.getString("COLUMN_NAME"));
                        columnObj.addProperty("typeName", columns.getString("TYPE_NAME"));
                        columnObj.addProperty("size", columns.getInt("COLUMN_SIZE"));
                        columnObj.addProperty("nullable", columns.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                        columnsArray.add(columnObj);
                    }
                }

                tableObj.add("columns", columnsArray);
                tablesArray.add(tableObj);
            }

            result.add("tables", tablesArray);
            result.addProperty("status", "success");

        } catch (SQLException e) {
            e.printStackTrace();
            result.addProperty("status", "fail");
            result.addProperty("message", "Error fetching metadata: " + e.getMessage());
        }
        System.out.println(result.toString());
        out.write(result.toString());
    }
}