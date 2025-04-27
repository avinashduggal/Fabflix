let search_form = $(".search_form");

function searchRedirect() {
    window.location.replace("movie-list.html");
}

function submitSearch(formSubmitEvent) {
    console.log("submit search form");
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/search", {
            method: "GET",
            data: search_form.serialize(),
            success: searchRedirect
        }
    );
}

search_form.submit(submitSearch);