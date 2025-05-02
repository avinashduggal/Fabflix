import java.sql.*;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.List;

public class ParserInserter implements AutoCloseable {

    private String insertMoviesQuery = "INSERT IGNORE INTO movies (id, title, year, director) VALUES (?, ?, ?, ?)";
    private String findGenresQuery = "SELECT id, name FROM genres";
    private String insertGenreQuery = "INSERT IGNORE INTO genres (name) VALUES (?);";
    private String insertGenresInMoviesQuery = "INSERT IGNORE INTO genres_in_movies (genreId, movieId) VALUES (?, ?);";
    Connection connection;

    public ParserInserter() {
        try {
            // parsermovies is a temporary database so I don't screw up the moviedb.
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/parsermovies", "mytestuser", "My6$Password");
            connection.setAutoCommit(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void fillGenres(HashMap<String, Integer> genreToId) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(findGenresQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next())
                genreToId.put(resultSet.getString("name"), resultSet.getInt("id"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void insertGenre(HashMap<String, Integer> genreToId, String newGenre) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertGenreQuery, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, newGenre);
            preparedStatement.executeUpdate();
            try (ResultSet rs = preparedStatement.getGeneratedKeys()) {
                if (rs.next()) {
                    int lastInsertId = rs.getInt(1);
                    genreToId.put(newGenre, lastInsertId);
                }
            }
            connection.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Adds a batch of 75 movies.
    public void addMovies(List<Movie> movies) {
        try (PreparedStatement movieQuery = connection.prepareStatement(insertMoviesQuery);
             PreparedStatement genresInMoviesQuery = connection.prepareStatement(insertGenresInMoviesQuery)) {
            for (Movie movie : movies) {
                movieQuery.setString(1, movie.getId());
                movieQuery.setString(2, movie.getTitle());
                movieQuery.setInt(3, movie.getYear());
                movieQuery.setString(4, movie.getDirector());
                movieQuery.addBatch();
                genresInMoviesQuery.setString(2, movie.getId());
                for (Integer id : movie.getGenres()) {
                    genresInMoviesQuery.setInt(1, id);
                    genresInMoviesQuery.addBatch();
                }
            }

            movieQuery.executeBatch();
            genresInMoviesQuery.executeBatch();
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
