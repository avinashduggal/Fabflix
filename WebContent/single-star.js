// File: singleStar.js

/**
 * Processes the JSON object returned from the API and updates the HTML.
 * Expected JSON format:
 * {
 *   "star_name": "Star Name",
 *   "star_birth_year": "Birth Year or N/A",
 *   "movies": [
 *     {"movie_id": "xxx", "movie_title": "Movie Title"},
 *     ...
 *   ]
 * }
 */
function displaySingleStar(resultData) {
    console.log("handleSingleStar: Displaying Single Star details.", resultData);

    // Update the star name and birth year elements.
    $("#star_name").text(resultData.star_name);
    $("#star_birth_year").text(resultData.star_birth_year);

    // Update the movies table.
    const movieTableBodyElement = $("#movie_table_body");
    for (let i = 0; i < resultData.movies.length; i++) {
        const movie = resultData.movies[i];
        let rowHTML = "<tr>";
        // Hyperlink the movie title to the single movie page.
        rowHTML += '<td><a href="single-movie.html?id=' + movie.movie_id + '">'
            + movie.movie_title + '</a></td>';
        rowHTML += "</tr>";
        movieTableBodyElement.append(rowHTML);
    }
}

// Get the star id from the URL query string.
const urlParams = new URLSearchParams(window.location.search);
const starId = urlParams.get("id");

// Make AJAX GET request to the single star servlet.
jQuery.ajax({
    dataType: "json", // Specify expected response data type.
    method: "GET",
    url: "api/single-star?id=" + starId,
    success: (resultData) => displaySingleStar(resultData),
    error: (error) => console.log("Error fetching star data", error)
});
