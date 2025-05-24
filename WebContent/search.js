let search_form = $(".search_form");
let main_search_form = $(".main_search_form");

function searchRedirect() {
    window.location.replace("movie-list.html");
}

function submitMainSearch(formSubmitEvent) {
    console.log("submit main search form (full-text search)");
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/search", {
            method: "GET",
            data: main_search_form.serialize(),
            success: searchRedirect
        }
    );
}

function submitAdvancedSearch(formSubmitEvent) {
    console.log("submit advanced search form");
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/search", {
            method: "GET",
            data: search_form.serialize(),
            success: searchRedirect
        }
    );
}

main_search_form.submit(submitMainSearch);
search_form.submit(submitAdvancedSearch);