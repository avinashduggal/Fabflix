let currentPage = 1;
let pageSize = 10;
let sortBy = "rating";
let sortOrder = "DESC";
let currentGenre = null;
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
            clearSessionThenFetch(genreId);
        });
}

function clearSessionThenFetch(newGenre) {
    $.ajax({
        url: "api/clear-session-state",
        method: "POST",
        success: () => {
            currentGenre = newGenre;
            currentPage  = 1;
            primaryField  = "rating";
            secondaryField= "title";
            primaryOrder  = "DESC";
            secondaryOrder= "ASC";
            pageSize      = 10;
            fetchMovieData();
        },
        error: () => {
            currentGenre = newGenre;
            currentPage  = 1;
            primaryField  = "rating";
            secondaryField= "title";
            primaryOrder  = "DESC";
            secondaryOrder= "ASC";
            pageSize      = 10;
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
            rowHTML += `<a href="#"` + ` data-genre="${g.genre_id}">` + `${g.genre_name}</a>`;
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
        rowHTML += "</tr>";

        movieTableBodyElement.append(rowHTML);
    }
}

function fetchMovieData() {
    jQuery.ajax({
        dataType: "json",
        method: "GET",
        url: "api/movie-list",
        data: {
            page:        currentPage,
            pageSize:    pageSize,
            primary:     primaryField,
            secondary:   secondaryField,
            primaryOrd:  primaryOrder,
            secondaryOrd: secondaryOrder,
            genre:       currentGenre
        },
        success: (resultData) => displayMovies(resultData),
        error: (error) => console.log("Error fetching movie list data", error)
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
            if (sessionData.currentGenre) currentGenre = sessionData.currentGenre;

            $("#page-size-select").val(pageSize);
            $("#primary-field").val(primaryField);
            $("#secondary-field").val(secondaryField);
            $("#primary-order").text(primaryOrder === "ASC" ? "▲" : "▼");
            $("#secondary-order").text(secondaryOrder === "ASC" ? "▲" : "▼");

            fetchMovieData();
        },
        error: () => {
            fetchMovieData();
        }
    });
}

$(document).ready(function() {
    handlePagination();
    handleSorting();
    updateSortIndicators();
    setupGenreClicks();
    fetchMovieDataWithSessionState();
});