import java.util.ArrayList;

public class Movie {

    private String id;
    private String title;
    private int year;
    private String director;
    private ArrayList<Integer> genreIds;
    // private double rating;

    // Placeholders. A check will be performed to make sure these placeholders do not exist before we insert.
    public Movie(){
        this.id = ".";
        this.title = ".";
        this.year = -1;
        this.director = ".";
        this.genreIds = new ArrayList<>();
        // this.rating = -1;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public ArrayList<Integer> getGenres() {
        return genreIds;
    }

    public void addGenre(Integer genre) {
        genreIds.add(genre);
    }

//    public double getRating() {
//        return rating;
//    }
//
//    public void setRating(double rating) {
//        this.rating = rating;
//    }

    public String toString() {
        return "Movie Details - " +
                "ID: " + (!getId().equals(".") ? getId() : "NULL") +
                ", " +
                "Title: " + (!getTitle().equals(".") ? getTitle() : "NULL") +
                ", " +
                "Year: " + (getYear() != -1 ? getYear() : "NULL") +
                ", " +
                "Director: " + (!getDirector().equals(".") ? getDirector() : "NULL") +
                ", " +
                "Genre IDs: " + getGenres();
    }
}
