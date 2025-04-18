// File adopted from CS122B API example.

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

function displayTopTwenty(resultData) {
    console.log("displayTopTwenty: Displaying the Top 20 movies.");

    let movieTableBodyElement = jQuery("#movie_table_body");

    // Iterate through resultData, no more than 20 entries
    for (let i = 0; i < Math.min(20, resultData.length); ++i) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        //Rank
        rowHTML += '<th><center>' + String(i+1) + '</center></th>';
        // Title
        rowHTML += '<th><a href="single-movie.html?id=' + resultData[i]['movie_id'] + '">' + resultData[i]['movie_title'] + '</a> </th>'
        // Year
        rowHTML += "<th>" + resultData[i]['movie_year']  + "</th>";
        // Director
        rowHTML += "<th>" + resultData[i]['movie_director']  + "</th>";
        // Genres
        rowHTML += "<th>";
        let genreLen = resultData[i]['genres'].length;
        for (let j = 0; j < Math.min(2, genreLen - 1); ++j) {
            rowHTML += resultData[i]['genres'][j] + ', ';
        }
        if (genreLen > 0)
            rowHTML += resultData[i]['genres'][genreLen - 1];
        rowHTML += "</th>";
        // Stars
        rowHTML += "<th>";
        let starLen = resultData[i]['stars'].length;
        for (let j = 0; j < Math.min(2, starLen - 1); ++j) {
            rowHTML += '<a href="single-star.html?id=' + resultData[i]['stars'][j]['star_id'] + '">' + resultData[i]['stars'][j]['star_name'] + '</a>' + ', ';
        }
        if (starLen > 0)
            rowHTML += '<a href="single-star.html?id=' + resultData[i]['stars'][starLen - 1]['star_id'] + '">' + resultData[i]['stars'][starLen - 1]['star_name'] + '</a>'
        rowHTML += "</th>";
        // Rating
        rowHTML += "<th><center>" + resultData[i]["movie_rating"] + "</center></th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }
}

// Makes the HTTP GET request and registers on success callback function displayTopTwenty
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movies-home",
    success: (resultData) => displayTopTwenty(resultData),
    error: (error) => console.log("Error fetching movie list data", error)
});