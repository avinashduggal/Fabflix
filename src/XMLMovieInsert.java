import javax.sql.DataSource;
import java.sql.*;
import java.sql.PreparedStatement;
import java.util.List;

public class XMLMovieInsert implements AutoCloseable {

    private String insertQuery = "INSERT IGNORE INTO movies (id, title, year, director) VALUES (?, ?, ?, ?)";
    Connection connection;

    public XMLMovieInsert() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/parsermovies", "mytestuser", "My6$Password");
            connection.setAutoCommit(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Adds a batch of 50 movies.
    public void addMovies(List<Movie> movies) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
            for (Movie movie : movies) {
                preparedStatement.setString(1, movie.getId());
                preparedStatement.setString(2, movie.getTitle());
                preparedStatement.setInt(3, movie.getYear());
                preparedStatement.setString(4, movie.getDirector());
                preparedStatement.addBatch();
            }

            preparedStatement.executeBatch();
            connection.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.setAutoCommit(true);
                connection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
