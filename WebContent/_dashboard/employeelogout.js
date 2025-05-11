$(document).ready(() => {
    const logout_button = $("#logout_button");

    function handleEmployeeLogout() {
        window.location.replace("employee_login.html");
    }

    function submitEmployeeLogout(event) {
        event.preventDefault();
        console.log("Employee Logout");

        $.ajax("api/employeeLogout", {
            method: "GET",
            success: handleEmployeeLogout,
            error: err => {
                console.error("Logout failed:", err);
            }
        });
    }

    logout_button.click(submitEmployeeLogout);
});
