package movies;

public class StarInMovie {
    private String name;
    private String movieId;

    public StarInMovie() {
        name = ".";
        movieId = ".";
    }

    public String getName() {
        return name;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String toString() {
        return "movies.Star in movies.Movie Details - Name: " + (!getName().equals(".") ? getName() : "NULL") + ", MovieId: " + (!getMovieId().equals(".") ? getMovieId() : "NULL");
    }
}
