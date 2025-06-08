package movies.utility;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilityFunctions {
    public static void writeResponse(JsonObject jsonObject, HttpServletResponse response, int status) throws IOException {
        try (PrintWriter out = response.getWriter()) {
            out.write(jsonObject.toString());
        }
        response.setStatus(status);
    }

    public static void writeResponse(JsonArray jsonArray, HttpServletResponse response, int status) throws IOException {
        try (PrintWriter out = response.getWriter()) {
            out.write(jsonArray.toString());
        }
        response.setStatus(status);
    }

    public static void reportError(Exception e, HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("errorMessage", e.getMessage());
        request.getServletContext().log("Error:", e);
        writeResponse(jsonObject, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }

    public static void reportSuccess(JsonArray jsonArray, HttpServletResponse response) throws IOException {
        writeResponse(jsonArray, response, HttpServletResponse.SC_OK);
    }

    public static void reportSuccess(JsonObject jsonObject, HttpServletResponse response) throws IOException {
        writeResponse(jsonObject, response, HttpServletResponse.SC_OK);
    }

    public static void addFieldProperty(ResultSet rs, String field, JsonObject obj, String item) throws SQLException {
        String fieldData = rs.getString(field);
        obj.addProperty(item + "_" + field, fieldData);
    }

    public static void addFieldPropertiesWithArray(ResultSet rs, String[] fieldArray, JsonObject obj, String item) throws SQLException {
        for (String field : fieldArray)
            addFieldProperty(rs, field, obj, item);
    }
}