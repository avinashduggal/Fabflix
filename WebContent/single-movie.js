// File adopted from CS122B API example.

/**
 * Processes the JSON object returned from the API and updates the HTML.
 * Expected JSON format:
 * {
 *   "movie_title": "Title",
 *   "movie_year": "Year",
 *   "movie_director": "Director",
 *   "movie_rating": "Rating",
 *   "genres": [
 *     {"id": "xxx", "name": "Genre1"},
 *     {"id": "yyy", "name": "Genre2"}, ...
 *   ],
 *   "stars": [
 *     {"star_id": "xxx", "star_name": "Star Name", "movie_count": 10},
 *     ...
 *   ]
 * }
 */
function singleMovie(resultData) {
    console.log("singleMovie: Displaying the Single Movie.", resultData);

    $("#title").text(resultData.movie_title);
    $("#year").text(resultData.movie_year);
    $("#director").text(resultData.movie_director);
    $("#rating").text(resultData.movie_rating);
    $("#add-to-cart-btn")
        .show()
        .attr("data-movie-id", resultData.movie_id);

    let genreTableBodyElement = jQuery("#genre_table_body");
    if (resultData.genres) {
        resultData.genres.forEach(function(genre) {
            let rowHTML = '<tr><td><a href="#"' + ' data-genre="' + genre.id + '">' + genre.name + '</a></td></tr>';
            genreTableBodyElement.append(rowHTML);
        });
    }

    let starTableBodyElement = jQuery("#star_table_body");
    if (resultData.stars) {
        resultData.stars.forEach(function(star) {
            let rowHTML = "<tr><td><a href='single-star.html?id=" +
                star.star_id + "'>" + star.star_name + "</a></td></tr>";
            starTableBodyElement.append(rowHTML);
        });
    }

    $("#genre_table_body")
        .off("click", "a[data-genre]")
        .on("click", "a[data-genre]", function(e) {
            e.preventDefault();
            const genreId = $(this).data("genre");
            $.ajax("api/browse", {
                method: "POST",
                data: { type: 'genre', genreIndex: genreId },
                success: () => {window.location.replace("movie-list.html")}
            });
        });
}

$("#back-to-list").click(function() {
    window.location.href = "movie-list.html";
});

$(document).ready(function() {
    const urlParams = new URLSearchParams(window.location.search);
    const movieId = urlParams.get("id");
    console.log("Movie ID from URL:", movieId);

    $("#add-to-cart-btn").click(function() {
        $.ajax({
            url: "api/shopping-cart",
            method: "POST",
            data: { action: "add", movieId: movieId },
        })
            .done(response => {
                if (response.status === "success") {
                    alert("Movie added to cart!");
                } else {
                    alert("Error: " + response.message);
                }
            })
            .fail((jqXHR, textStatus) => {
                console.error("Cart API failed:", textStatus);
                alert("Could not contact server. Please try again later.");
            });
    });

    $.ajax({
        dataType: "json",
        method: "GET",
        url: `api/single-movie?id=${movieId}`,
        success: singleMovie,
        error: (err) => console.error("Error fetching movie data", err)
    });
});