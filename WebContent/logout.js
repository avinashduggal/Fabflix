let logout_button = $("#logout_button");

function handleLogout() {
    window.location.replace("login.html");
}

function submitLogout(formSubmitEvent) {
    console.log("Logout");
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/logout", {
            method: "GET",
            success: handleLogout
        }
    );
}

logout_button.submit(submitLogout);