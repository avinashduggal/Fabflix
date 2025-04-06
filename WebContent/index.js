// File adopted from CS122B API example.

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */
function displayTopTwenty(resultData) {
    console.log("handleStarResult: populating star table from resultData");

    // Populate the star table
    // Find the empty table body by id "star_table_body"
    let starTableBodyElement = jQuery("#movie_table_body");

    // Iterate through resultData, no more than 20 entries
    for (let i = 0; i < Math.min(20, resultData.length); ++i) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        // Title
        rowHTML += "<th>" + resultData[i]['movie_title']  + "</th>";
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
            rowHTML += '<a href="single-star.html?id=' + resultData[i]['stars'][j]['star_id'] + '">' + resultData[i]['stars'][j]['star_name'] + '<\a>' + ', ';
        }
        if (starLen > 0)
            rowHTML += '<a href="single-star.html?id=' + resultData[i]['stars'][starLen - 1]['star_id'] + '">' + resultData[i]['stars'][starLen - 1]['star_name'] + '<\a>'
        rowHTML += "</th>";
        // Rating
        rowHTML += "<th>" + resultData[i]["movie_rating"] + "</th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        starTableBodyElement.append(rowHTML);
    }
}


/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */

// Makes the HTTP GET request and registers on success callback function handleStarResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movies-home", // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => displayTopTwenty(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});