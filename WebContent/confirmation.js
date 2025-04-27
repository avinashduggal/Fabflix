function loadReceipt() {
    $.ajax({
        url: 'api/confirmation',
        method: 'GET',
        dataType: 'json',
        success: (resultData) => displayReceipt(resultData)
    });
}

function displayReceipt(resultData) {
    const saleItems = resultData.saleItems;
    const salePrice = resultData.salePrice;
    const saleId = resultData.saleId;
    console.log(saleItems);
    console.log(salePrice);
    console.log(saleId);
    $('#sale-id').html('Sale ID: ' + saleId);

    $('#sale-items').empty();

    if (saleItems.length === 0) {
        $('#sale-items').html('<tr><td colspan="5" class="text-center">No sale found.</td></tr>');
    }
    else {
        $.each(saleItems, function(i, item) {
            const row = `
                <tr data-movie-id="${item.movieId}">
                    <td class="white-out">${item.title}</td>
                    <td class="white-out">$${item.price.toFixed(2)}</td>
                    <td class="white-out"><span class="quantity">${item.quantity}</span></td>
                    <td class="white-out">$${item.subtotal.toFixed(2)}</td>
                </tr>
            `;
            $('#sale-items').append(row);
        });
    }

    $('#sale-price').text('$' + salePrice.toFixed(2));
}

$("#back-to-list").click(function() {
    window.location.href = "movie-list.html";
});

$(document).ready(function() {
    loadReceipt();
});