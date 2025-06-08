package movies;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Star {
    private String id;
    private String name;
    private int dob;

    public Star() {
        id = ".";
        name = ".";
        dob = -1;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getDob() {
        return dob;
    }

    private void setId() {
        // Uses SHA-256 encoding to generate a (relatively) unique ID.
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = messageDigest.digest(this.name.getBytes(StandardCharsets.UTF_8));
            BigInteger noHash = new BigInteger(1, hashBytes);
            String hashStr = noHash.toString(16);
            this.id = hashStr.substring(0, 10);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String generateId(String name) {
        // Uses SHA-256 encoding to generate a (relatively) unique ID.
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = messageDigest.digest(name.getBytes(StandardCharsets.UTF_8));
            BigInteger noHash = new BigInteger(1, hashBytes);
            String hashStr = noHash.toString(16);
            return hashStr.substring(0, 10);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void setName(String name) {
        this.name = name;
        setId();
    }

    public void setDob(int dob) {
        this.dob = dob;
    }

    public String toString() {
        return "movies.Star Details - " +
                "ID: " + (!getId().equals(".") ? getId() : "NULL") +
                ", " +
                "Name: " + (!getName().equals(".") ? getName() : "NULL") +
                ", " +
                "DoB: " + (getDob() != -1 ? getDob() : "NULL");
    }
}


