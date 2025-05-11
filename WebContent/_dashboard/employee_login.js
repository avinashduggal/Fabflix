// Code adapted from CS 122B Project2 Login Example for employee login.

let employeelogin_form = $("#login_form");

function handleEmployeeLoginResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);

    console.log("handle employee login response");
    console.log(resultDataJson);
    console.log(resultDataJson["status"]);

    if (resultDataJson["status"] === "success") {
        window.location.replace("home.html");
    } else {
        console.log("show error message");
        console.log(resultDataJson["message"]);
        $("#login_error_message").text(resultDataJson["message"]);
    }
}

function submitEmployeeLoginForm(event) {
    console.log("submit employee login form");
    event.preventDefault();

    $.ajax(
        "api/login", {
            method: "POST",
            data: employeelogin_form.serialize(),
            success: handleEmployeeLoginResult,
            error: () => {console.log("Nothing happened");}
        }
    );
}

employeelogin_form.submit(submitEmployeeLoginForm);
