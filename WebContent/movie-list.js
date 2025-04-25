// File adopted from CS122B API example.

let currentPage = 1;
let pageSize = 10;
let sortBy = "rating";
let sortOrder = "DESC";
let primaryField   = "rating";
let secondaryField = "title";
let primaryOrder   = "DESC";
let secondaryOrder = "ASC";

function handlePagination() {
    $("#prev-page").click(prevPage);
    $("#next-page").click(nextPage);

    $("#prev-page-bottom").click(prevPage);
    $("#next-page-bottom").click(nextPage);

    $("#page-size-select").change(function() {
        pageSize = +$(this).val();
        currentPage = 1;
        fetchMovieData();
    });
}

function prevPage() {
    if (currentPage > 1) {
        currentPage--;
        fetchMovieData();
    }
}

function nextPage() {
    currentPage++;
    fetchMovieData();
}

function handleSorting() {
    $("#primary-field").on("change", function() {
        primaryField = $(this).val();
        secondaryField = (primaryField === "title" ? "rating" : "title");
        $("#secondary-field").val(secondaryField);
        fetchMovieData();
    });

    $("#secondary-field").on("change", function() {
        secondaryField = $(this).val();
        fetchMovieData();
    });

    $("#primary-order").on("click", function() {
        primaryOrder = (primaryOrder === "ASC" ? "DESC" : "ASC");
        $(this).text(primaryOrder === "ASC" ? "▲" : "▼");
        fetchMovieData();
    });

    $("#secondary-order").on("click", function() {
        secondaryOrder = (secondaryOrder === "ASC" ? "DESC" : "ASC");
        $(this).text(secondaryOrder === "ASC" ? "▲" : "▼");
        fetchMovieData();
    });
}

function updateSortIndicators() {
    $(".sort-indicator").remove();
    const indicator = sortOrder === "ASC" ? "▲" : "▼";
    $(`#sort-${sortBy}`).append(`<span class="sort-indicator">${indicator}</span>`);
}

function setupGenreClicks() {
    $("#movie_table_body")
        .off("click", "a[data-genre]")
        .on("click", "a[data-genre]", function(e) {
            e.preventDefault();
            const genreId = $(this).data("genre");
            $.ajax("api/browse", {
                method: "POST",
                data: { type: 'genre', genreIndex: genreId },
                success: () => fetchMovieData()
            });
        });
}

function clearSessionThenFetch(newGenre) {
    $.ajax({
        url: "api/clear-session-state",
        method: "POST",
        success: () => {
            currentPage  = 1;
            fetchMovieData();
        },
        error: () => {
            currentPage  = 1;
            fetchMovieData();
        }
    });
}

function displayMovies(resultData) {
    console.log("displayMovies: Displaying movie results.");

    let movieTableBodyElement = jQuery("#movie_table_body");
    movieTableBodyElement.empty();

    const movies = resultData.movies;

    $("#current-page-info").text(`Page ${resultData.currentPage} of ${resultData.totalPages}`);
    $("#current-page-info-bottom").text(`Page ${resultData.currentPage} of ${resultData.totalPages}`);
    $("#prev-page").prop("disabled", resultData.currentPage <= 1);
    $("#prev-page-bottom").prop("disabled", resultData.currentPage <= 1);
    $("#next-page").prop("disabled", resultData.currentPage >= resultData.totalPages);
    $("#next-page-bottom").prop("disabled", resultData.currentPage >= resultData.totalPages);

    // Display movies
    for (let i = 0; i < movies.length; i++) {
        let rowHTML = "";
        rowHTML += "<tr>";

        rowHTML += '<th><a href="single-movie.html?id=' + movies[i]['movie_id'] + '">' + movies[i]['movie_title'] + '</a> </th>';

        rowHTML += "<th>" + movies[i]['movie_year'] + "</th>";

        rowHTML += "<th>" + movies[i]['movie_director'] + "</th>";

        rowHTML += "<th>";
        let genres = movies[i].genres;
        for (let j = 0; j < genres.length; j++) {
            if (j > 0) rowHTML += ', ';
            const g = genres[j];
            rowHTML += '<a href="#"' + ' data-genre="' + g.genre_id + '">' + g.genre_name + '</a>';
        }
        rowHTML += "</th>";

        rowHTML += "<th>";
        let stars = movies[i]['stars'];
        for (let j = 0; j < stars.length; j++) {
            if (j > 0) rowHTML += ', ';
            rowHTML += '<a href="single-star.html?id=' + stars[j]['star_id'] + '">' + stars[j]['star_name'] + '</a>';
        }
        rowHTML += "</th>";

        rowHTML += "<th><center>" + movies[i]["movie_rating"] + "</center></th>";

        rowHTML += "<th><button class='btn btn-sm btn-primary add-to-cart' data-movie-id='" +
            movies[i]['movie_id'] + "'>Add to Cart</button></th>";

        rowHTML += "</tr>";

        movieTableBodyElement.append(rowHTML);
    }
}

function fetchMovieData() {
    jQuery.ajax({
        method: "POST",
        url: "api/set-session-state",
        data: {
            page:        currentPage,
            pageSize:    pageSize,
            primary:     primaryField,
            secondary:   secondaryField,
            primaryOrd:  primaryOrder,
            secondaryOrd: secondaryOrder,
        },
        success: () => {
            console.log("How about here?");
            jQuery.ajax({
                dataType: "json",
                method: "GET",
                url: "api/movie-list",
                success: (resultData) => displayMovies(resultData),
                error: (error) => console.log("Error fetching movie list data", error)
            });
        },
        error: (error) => console.log(error)
    });
}

function fetchMovieDataWithSessionState() {
    jQuery.ajax({
        dataType: "json",
        method: "GET",
        url: "api/get-session-state",
        success: (sessionData) => {
            if (sessionData.currentPage) currentPage = sessionData.currentPage;
            if (sessionData.pageSize) pageSize = sessionData.pageSize;
            if (sessionData.primaryField) primaryField = sessionData.primaryField;
            if (sessionData.secondaryField) secondaryField = sessionData.secondaryField;
            if (sessionData.primaryOrder) primaryOrder = sessionData.primaryOrder;
            if (sessionData.secondaryOrder) secondaryOrder = sessionData.secondaryOrder;

            $("#page-size-select").val(pageSize);
            $("#primary-field").val(primaryField);
            $("#secondary-field").val(secondaryField);
            $("#primary-order").text(primaryOrder === "ASC" ? "▲" : "▼");
            $("#secondary-order").text(secondaryOrder === "ASC" ? "▲" : "▼");
            console.log("Did we get here?");
            fetchMovieData();
        },
        error: () => {
            fetchMovieData();
        }
    });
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
    console.log("Hello?");
    handlePagination();
    handleSorting();
    updateSortIndicators();
    setupGenreClicks();
    setupAddToCartButtons();
    fetchMovieDataWithSessionState();
});