// File adopted from CS122B API example.

function displayTopTwenty(movies) {
    console.log("displayTopTwenty: Displaying the Top 20 movies.");

    let movieTableBodyElement = jQuery("#movie_table_body");

    // Iterate through movies, no more than 20 entries
    for (let i = 0; i < Math.min(20, movies.length); ++i) {
        // Concatenate the html tags with movies jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        //Rank
        rowHTML += '<th><center>' + String(i+1) + '</center></th>';
        // Title
        rowHTML += '<th><a href="single-movie.html?id=' + movies[i]['movie_id'] + '">' + movies[i]['movie_title'] + '</a> </th>'
        // Year
        rowHTML += "<th>" + movies[i]['movie_year']  + "</th>";
        // Director
        rowHTML += "<th>" + movies[i]['movie_director']  + "</th>";
        // Genres
        rowHTML += "<th>";
        let genreLen = movies[i]['genres'].length;
        for (let j = 0; j < Math.min(2, genreLen - 1); ++j) {
            rowHTML += movies[i]['genres'][j] + ', ';
        }
        if (genreLen > 0)
            rowHTML += movies[i]['genres'][genreLen - 1];
        rowHTML += "</th>";
        // Stars
        rowHTML += "<th>";
        let starLen = movies[i]['stars'].length;
        for (let j = 0; j < Math.min(2, starLen - 1); ++j) {
            rowHTML += '<a href="single-star.html?id=' + movies[i]['stars'][j]['star_id'] + '">' + movies[i]['stars'][j]['star_name'] + '</a>' + ', ';
        }
        if (starLen > 0)
            rowHTML += '<a href="single-star.html?id=' + movies[i]['stars'][starLen - 1]['star_id'] + '">' + movies[i]['stars'][starLen - 1]['star_name'] + '</a>'
        rowHTML += "</th>";
        // Rating
        rowHTML += "<th><center>" + movies[i]["movie_rating"] + "</center></th>";
        rowHTML += "<th><button class='btn btn-sm btn-primary add-to-cart' data-movie-id='" +
            movies[i]['movie_id'] + "'>Add to Cart</button></th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }
}

function setupAddToCartButtons() {
    $("#movie_table_body").on("click", ".add-to-cart", function() {
        const movieId = $(this).data("movie-id");
        $.ajax({
            url: 'api/shopping-cart',
            method: 'POST',
            data: {
                action: 'add',
                movieId: movieId
            },
            success: function(response) {
                if (response.status === 'success') {
                    alert('Movie added to cart!');
                } else {
                    alert('Error: ' + response.message);
                }
            }
        });
    });
}

$(document).ready(function() {
    setupAddToCartButtons();
    $.ajax({
        dataType: "json",
        method: "GET",
        url: "api/movies-top20",
        success: displayTopTwenty,
        error: (err) => console.error("Error fetching movie list:", err)
    });
});