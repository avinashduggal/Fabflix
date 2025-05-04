import java.sql.*;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.List;

public class ParserInserter implements AutoCloseable {

    private final String insertMoviesQuery = "INSERT IGNORE INTO movies (id, title, year, director) VALUES (?, ?, ?, ?)";
    private final String findGenresQuery = "SELECT id, name FROM genres";
    private final String insertGenreQuery = "INSERT IGNORE INTO genres (name) VALUES (?);";
    private final String insertGenresInMoviesQuery = "INSERT IGNORE INTO genres_in_movies (genreId, movieId) VALUES (?, ?);";
    private final String checkDuplicateStarsQuery = "SELECT COUNT(*) FROM stars WHERE name = ?";
    private final String insertStarsQuery = "INSERT IGNORE INTO stars (id, name, birthYear) VALUES (?, ?, ?);";
    private final String findStarIdQuery = "SELECT id FROM stars WHERE name = ?";
    private final String insertStarsInMoviesQuery = "INSERT IGNORE INTO stars_in_movies (starId, movieId) VALUES (?, ?);";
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

    public void addStars(List<Star> stars) {
        try (PreparedStatement check = connection.prepareStatement(checkDuplicateStarsQuery);
             PreparedStatement starsQuery = connection.prepareStatement(insertStarsQuery)) {
            for (Star star : stars) {
                check.setString(1, star.getName());
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        starsQuery.setString(1, star.getId());
                        starsQuery.setString(2, star.getName());
                        if (star.getDob() == -1) {
                            starsQuery.setNull(3, Types.INTEGER);
                        } else {
                            starsQuery.setInt(3, star.getDob());
                        }
                        starsQuery.addBatch();
                    }
                }
            }

            starsQuery.executeBatch();
            connection.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addStarsInMovies(List<StarInMovie> starInMovies) {
        try (PreparedStatement findStar = connection.prepareStatement(findStarIdQuery);
             PreparedStatement starsInMoviesQuery = connection.prepareStatement(insertStarsInMoviesQuery);
             PreparedStatement insertStars = connection.prepareStatement(insertStarsQuery)) {
            for (StarInMovie sim : starInMovies) {
                findStar.setString(1, sim.getName());
                try (ResultSet rs = findStar.executeQuery()) {
                    String starId;
                    // If this star is in the database, insert them into stars_in_movies.
                    if (rs.next()) {
                        starId = rs.getString("id");
                    }
                    // Otherwise, insert into stars first (with no birthYear).
                    else {
                        starId = Star.generateId(sim.getName());
                        insertStars.setString(1, starId);
                        insertStars.setString(2, sim.getName());
                        insertStars.setNull(3, Types.INTEGER);
                        insertStars.addBatch();
                    }
                    // Then, insert into stars_in_movies.
                    starsInMoviesQuery.setString(1, starId);
                    starsInMoviesQuery.setString(2, sim.getMovieId());
                    starsInMoviesQuery.addBatch();
                }
            }

            insertStars.executeBatch();
            starsInMoviesQuery.executeBatch();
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
