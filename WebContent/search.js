let search_form = $("#search_form");

function submitSearch(formSubmitEvent) {
    console.log("submit search form");
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/login", {
            method: "GET",
            data: search_form.serialize(),
            success: searchRedirect
        }
    );
}

// Bind the submit action of the form to a handler function
search_form.submit(submitSearch);