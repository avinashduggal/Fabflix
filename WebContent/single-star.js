// File adopted from CS122B API example.

/**
 * Processes the JSON object returned from the API and updates the HTML.
 * Expected JSON format:
 * {
 *   "star_name": "Star Name",
 *   "star_birth_year": "Birth Year or N/A",
 *   "movies": [
 *     {"movie_id": "xxx", "movie_title": "Movie Title", "movie_year": "2023"},
 *     ...
 *   ]
 * }
 */
function displaySingleStar(resultData) {
    console.log("handleSingleStar: Displaying Single Star details.", resultData);

    $("#star_name").text(resultData.star_name);
    $("#star_birth_year").text(resultData.star_birth_year);

    const movieTableBodyElement = $("#movie_table_body");
    for (let i = 0; i < resultData.movies.length; i++) {
        const movie = resultData.movies[i];
        let rowHTML = "<tr>";
        rowHTML += '<td><a href="single-movie.html?id=' + movie.movie_id + '">'
            + movie.movie_title + '</a></td>';
        rowHTML += '<td>' + movie.movie_year + '</td>';
        rowHTML += "</tr>";
        movieTableBodyElement.append(rowHTML);
    }
}

$("#back-to-list").click(function() {
    window.location.href = "movie-list.html";
});

const urlParams = new URLSearchParams(window.location.search);
const starId = urlParams.get("id");

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/single-star?id=" + starId,
    success: (resultData) => displaySingleStar(resultData),
    error: (error) => console.log("Error fetching star data", error)
});