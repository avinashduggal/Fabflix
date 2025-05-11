$(document).ready(() => {
    $("#star_form").submit(event => {
        event.preventDefault();
        $.ajax({
            url: "api/insertStar",
            method: "POST",
            data: $("#star_form").serialize(),
            success: handleStarResult
        });
    });

    function handleStarResult(response) {
        if (response.status === "success") {
            $("#star_message").html(
                `<div class="alert alert-success">${response.message}</div>`
            );
            $("#star_form")[0].reset();
        } else {
            $("#star_message").html(
                `<div class="alert alert-danger">${response.message}</div>`
            );
        }
    }

    $("#movie_form").submit(event => {
        event.preventDefault();

        const data = {
            title: $("#title").val(),
            year: $("#year").val(),
            director: $("#director").val(),
            star_name: $("#star_name").val(),
            genre_name: $("#genre_name").val()
        };
        const by = $("#star_birth_year").val().trim();
        if (by !== "") {
            data.star_birth_year = by;
        }

        $("#movie_message").html(
            `<div class="alert alert-info">Adding movie... Please wait.</div>`
        );

        $.ajax({
            url: "api/addMovie",
            method: "POST",
            data: data,
            success: handleMovieResult,
            error: function(xhr) {
                $("#movie_message").html(
                    `<div class="alert alert-danger">Error: ${xhr.responseText || "Unknown error occurred"}</div>`
                );
            }
        });
    });

    function handleMovieResult(response) {
        $("#movie_logs").empty();
        if (response.status === "success") {
            $("#movie_message").html(
                `<div class="alert alert-success">Movie added!</div>`
            );
            response.logs.forEach(msg => {
                $("#movie_logs").append(
                    `<li class="list-group-item">${msg}</li>`
                );
            });
            $("#movie_form")[0].reset();
        } else {
            $("#movie_message").html(
                `<div class="alert alert-danger">${response.message}</div>`
            );
        }
    }

    $("#load_metadata").click(() => {
        $("#metadata_container").empty();
        $.ajax({
            url: "api/metadata",
            method: "GET",
            success: buildMetadataTable
        });
    });

    function buildMetadataTable(data) {
        if (data.tables) {
            data.tables.forEach(table => {
                let tbl = $(`
          <h4>${table.tableName}</h4>
          <table class="table table-sm table-bordered">
            <thead><tr><th>Column</th><th>Type</th></tr></thead>
            <tbody></tbody>
          </table>
        `);
                table.columns.forEach(col => {
                    tbl.find("tbody").append(
                        `<tr><td>${col.columnName}</td><td>${col.typeName}</td></tr>`
                    );
                });
                $("#metadata_container").append(tbl);
            });
        } else {
            $("#metadata_container").html(
                `<div class="alert alert-warning">Unable to load metadata.</div>`
            );
        }
    }
});