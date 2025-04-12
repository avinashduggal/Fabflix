// File adopted from CS122B API example.

/**
 * Processes the JSON object returned from the API and updates the HTML.
 * Expected JSON format:
 * {
 *   "movie_title": "Title",
 *   "movie_year": "Year",
 *   "movie_director": "Director",
 *   "movie_rating": "Rating",
 *   "genres": [ "Genre1", "Genre2", ... ],
 *   "stars": [
 *       {"star_id": "xxx", "star_name": "Star Name"},
 *       ...
 *   ]
 * }
 */
function singleMovie(resultData) {
    console.log("singleMovie: Displaying the Single Movie.", resultData);

    // Update the movie details.
    $("#title").text(resultData.movie_title);
    $("#year").text(resultData.movie_year);
    $("#director").text(resultData.movie_director);
    $("#rating").text("Rating: " + resultData.movie_rating);

    // Process genres.
    let genreTableBodyElement = jQuery("#genre_table_body");
    if (resultData.genres) {
        resultData.genres.forEach(function(genre) {
            let rowHTML = "<tr><td>" + genre + "</td></tr>";
            genreTableBodyElement.append(rowHTML);
        });
    }

    // Process stars.
    let starTableBodyElement = jQuery("#star_table_body");
    if (resultData.stars) {
        resultData.stars.forEach(function(star) {
            let rowHTML = "<tr><td><a href='single-star.html?id=" + star.star_id + "'>" + star.star_name + "</a></td></tr>";
            starTableBodyElement.append(rowHTML);
        });
    }
}

// Use URLSearchParams to retrieve the movie id from the URL query string.
const urlParams = new URLSearchParams(window.location.search);
const movieId = urlParams.get("id");
console.log("Movie ID from URL:", movieId);

// Make AJAX GET request to the single movie servlet.
jQuery.ajax({
    dataType: "json", // Setting return data type.
    method: "GET", // Setting request method.
    url: "api/single-movie?id=" + movieId,
    success: (resultData) => singleMovie(resultData),
    error: (error) => console.log("Error fetching movie data", error)
});
