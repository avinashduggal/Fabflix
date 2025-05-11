function clearSessionThenNavigate(callback) {
    $.ajax({
        url: "api/clear-session-state",
        method: "POST",
        success: () => callback(),
        error:   () => callback()
    });
}

function displayGenres(genreList) {
    let genreBody = jQuery("#genre_body");
    let itemsPer = 5;
    let currentItems = 0;
    let rowHTML = "";
    for (let i = 0; i < genreList.length; ++i) {
        if (currentItems === 0)
            rowHTML += "<tr>";
        rowHTML += `<th class='genre_table_cell'><a href='#' class='genre_select' data-genre="${genreList[i].id}">${genreList[i].name}</a></th>`;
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

function browseByGenre(genreId) {
    clearSessionThenNavigate(() => {
        $.ajax("api/browse", {
            method: "POST",
            data: { type: 'genre', genreIndex: genreId },
            success: browseRedirect
        });
    });
}

function browseByTitle(index) {
    clearSessionThenNavigate(() => {
        let char;
        if (index < 26)
            char = String.fromCharCode(65 + index);
        else if (index < 36)
            char = String.fromCharCode(48 + index - 26);
        else
            char = "*";
        $.ajax("api/browse", {
            method: "POST",
            data: { type: 'title', titleCharacter: char },
            success: browseRedirect
        });
    });
}

function displayTitleChars() {
    let titleCharList = jQuery("#title_char_list")
    let letters = "";
    for (let i = 0; i < 26; i++)
        letters += "<a href='#' class='title_select'>" + String.fromCharCode(65 + i) + "</a> ";
    letters += "<br>"
    titleCharList.append(letters);
    let symbols = "";
    for (let i= 0; i <= 9; ++i)
        symbols += "<a href='#' class='title_select'>" + String.fromCharCode(48 + i) + "</a> ";
    symbols += "<a href='#' class='title_select'>*</a>";
    symbols += "<br>"
    titleCharList.append(symbols);
}

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/genres",
    success: (genreList) => {
        displayGenres(genreList);
        $(".genre_select").on("click", function(event) {
            event.preventDefault();
            const genreId = $(this).data("genre");
            browseByGenre(genreId);
        });
    },
});

displayTitleChars();

$(".title_select").each(function (index) {
    $(this).click(function (event) {
        event.preventDefault();
        browseByTitle(index);
    });
});