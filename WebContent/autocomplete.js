// autocomplete.js

$(function() {
    const CACHE_KEY = 'movie_suggestions_cache';

    // Load or init cache object in SessionStorage
    let cache = JSON.parse(sessionStorage.getItem(CACHE_KEY) || '{}');

    $('#main-search-box').autocomplete({
        lookup: function(query, doneCallback) {
            console.log("Autocomplete initiated for:", query);

            if (cache[query]) {
                console.log("Using cached suggestions for:", query);
                console.log(cache[query]);
                doneCallback({ suggestions: cache[query] });
                return;
            }

            console.log("Sending AJAX request for:", query);
            $.ajax({
                url: 'api/movie-suggestion',
                method: 'GET',
                data: { query: query },
                success: function(data) {
                    console.log("AJAX response:", data);
                    // Cache it
                    cache[query] = data;
                    sessionStorage.setItem(CACHE_KEY, JSON.stringify(cache));
                    doneCallback({ suggestions: data });
                },
                error: function(err) {
                    console.error("Autocomplete AJAX error:", err);
                    doneCallback({ suggestions: [] });
                }
            });
        },
        onSelect: function(suggestion) {
            console.log("Suggestion selected:", suggestion.value, suggestion.data.movieId);
            window.location.href = 'single-movie.html?id=' + suggestion.data.movieId;
        },
        deferRequestBy: 300,
        minChars: 3,
        triggerSelectOnValidInput: false,
        // ensure arrow keys navigate suggestions:
        autoSelectFirst: false
    });

    // If user presses Enter without selecting suggestion:
    $('#main-search-box').keypress(function(e) {
        if (e.keyCode === 13) {
            const val = $(this).val();
            console.log("Enter pressed without suggestion selection:", val);
            // fall back to full-text search
            $.ajax({
                url: 'api/search',
                method: 'GET',
                data: { query: val },
                success: () => { window.location = 'movie-list.html'; }
            });
        }
    });
});
