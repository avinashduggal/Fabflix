// File adopted from CS122B API example.

function loadCart() {
    $.ajax({
        url: 'api/shopping-cart',
        method: 'GET',
        dataType: 'json',
        success: function(data) {
            displayCart(data);
        },
        error: function(xhr, status, error) {
            showMessage('Error loading cart: ' + error, 'error');
        }
    });
}

function displayCart(data) {
    const cartItems = data.items;
    const totalPrice = data.totalPrice;

    $('#cart-items').empty();

    if (cartItems.length === 0) {
        $('#cart-items').html('<tr><td colspan="5" class="text-center">Your cart is empty</td></tr>');
        $('#checkout-button').prop('disabled', true);
    }

    else {
        $.each(cartItems, function(i, item) {
            const row = `
                <tr data-movie-id="${item.movieId}">
                    <td>${item.title}</td>
                    <td>$${item.price.toFixed(2)}</td>
                    <td>
                        <div class="quantity-controls">
                            <button class="btn btn-sm btn-secondary decrease-qty">-</button>
                            <span class="quantity">${item.quantity}</span>
                            <button class="btn btn-sm btn-secondary increase-qty">+</button>
                        </div>
                    </td>
                    <td>$${item.subtotal.toFixed(2)}</td>
                    <td>
                        <button class="btn btn-sm btn-danger remove-item">Remove</button>
                    </td>
                </tr>
            `;
            $('#cart-items').append(row);
        });

        $('#checkout-button').prop('disabled', false);
    }

    $('#total-price').text('$' + totalPrice.toFixed(2));
}

function setupEventHandlers() {
    $('#cart-items').on('click', '.increase-qty', function() {
        const movieId = $(this).closest('tr').data('movie-id');
        const currentQty = parseInt($(this).siblings('.quantity').text());
        updateCartItem(movieId, currentQty + 1);
    });

    $('#cart-items').on('click', '.decrease-qty', function() {
        const movieId = $(this).closest('tr').data('movie-id');
        const currentQty = parseInt($(this).siblings('.quantity').text());
        if (currentQty > 1) {
            updateCartItem(movieId, currentQty - 1);
        }
    });

    $('#cart-items').on('click', '.remove-item', function() {
        const movieId = $(this).closest('tr').data('movie-id');
        removeCartItem(movieId);
    });

    $('#checkout-button').click(function() {
        window.location.href = 'payment.html';
    });
}

function updateCartItem(movieId, quantity) {
    $.ajax({
        url: 'api/shopping-cart',
        method: 'POST',
        data: {
            action: 'update',
            movieId: movieId,
            quantity: quantity
        },
        success: function(response) {
            if (response.status === 'success') {
                loadCart();
            } else {
                showMessage(response.message, 'error');
            }
        },
        error: function(xhr, status, error) {
            showMessage('Error updating cart: ' + error, 'error');
        }
    });
}

function removeCartItem(movieId) {
    $.ajax({
        url: 'api/shopping-cart',
        method: 'POST',
        data: {
            action: 'remove',
            movieId: movieId
        },
        success: function(response) {
            if (response.status === 'success') {
                loadCart();
                showMessage('Item removed from cart', 'success');
            } else {
                showMessage(response.message, 'error');
            }
        },
        error: function(xhr, status, error) {
            showMessage('Error removing item: ' + error, 'error');
        }
    });
}

function showMessage(message, type) {
    const alertClass = type === 'error' ? 'alert-danger' : 'alert-success';
    const alertHtml = `
        <div class="alert ${alertClass} alert-dismissible fade show" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    `;
    $('#message-container').html(alertHtml);

    setTimeout(function() {
        $('.alert').alert('close');
    }, 3000);
}

$("#back-to-list").click(function() {
    window.location.href = "movie-list.html";
});

$(document).ready(function() {
    loadCart();
    setupEventHandlers();
});