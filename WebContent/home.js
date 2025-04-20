function displayGenres(genreList) {
    let genreBody = jQuery("#genre_body");
    let itemsPer = 5;
    let currentItems = 0;
    let rowHTML = "";
    for (let i = 0; i < genreList.length; ++i) {
        if (currentItems === 0)
            rowHTML += "<tr>";
        rowHTML += "<th class='genre_table_cell'><a href='#' class='genre_select'>" + genreList[i] + "</a></th>";
        ++currentItems;
        if (currentItems === itemsPer) {
            rowHTML += "</tr>";
            currentItems = 0;
        }
    }
    if (currentItems !== 0)
        rowHTML += "</tr>";
    genreBody.append(rowHTML);
}

function browseRedirect() {
    window.location.replace("movie-list.html");
}

function browseByGenre(index) {
    $.ajax(
        "api/browse", {
            method: "POST",
            data: {type : 'genre', genreIndex: index + 1},
            success: browseRedirect
        }
    );
}

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/genres",
    success: (genreList) => displayGenres(genreList),
});

setTimeout(function() {
    console.log($(".genre_select").length);
    $(".genre_select").each(function (index) {
        $(this).click(function (event) {
            event.preventDefault();
            browseByGenre(index);
        });
    });
}, 250); // The timeout is to give the webpage some time to actually generate the elements.