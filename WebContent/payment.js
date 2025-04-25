// File adopted from CS122B API example.

$(document).ready(function() {
    loadCartTotal();

    $('#payment-form').submit(function(e) {
        e.preventDefault();
        processPayment();
    });
});

function loadCartTotal() {
    $.ajax({
        url: 'api/shopping-cart',
        method: 'GET',
        dataType: 'json',
        success: function(data) {
            $('#total-amount').text('$' + data.totalPrice.toFixed(2));

            if (data.items.length === 0) {
                $('#submit-payment').prop('disabled', true);
                showMessage('Your cart is empty', 'error');
            }
        },
        error: function(xhr, status, error) {
            showMessage('Error loading cart data: ' + error, 'error');
        }
    });
}

function processPayment() {
    const formData = {
        firstName: $('#first-name').val(),
        lastName: $('#last-name').val(),
        creditCardNumber: $('#credit-card').val().replace(/\s/g, ''), // Remove spaces
        expirationDate: $('#expiration-date').val()
    };

    if (!validatePaymentForm(formData)) {
        return;
    }

    $('#payment-status').html('<div class="spinner-border" role="status"><span class="visually-hidden">Processing...</span></div>');
    $('#submit-payment').prop('disabled', true).text('Processing...');

    $.ajax({
        url: 'api/payment',
        method: 'POST',
        data: formData,
        success: function(response) {
            if (response.status === 'success') {
                showMessage('Payment successful! Redirecting to confirmation...', 'success');
                setTimeout(function() {
                    window.location.href = 'confirmation.html?saleId=' + response.saleId;
                }, 2000);
            } else {
                showMessage(response.message, 'error');
                $('#submit-payment').prop('disabled', false).text('Place Order');
            }
        },
        error: function(xhr, status, error) {
            showMessage('Payment processing error: ' + error, 'error');
            $('#submit-payment').prop('disabled', false).text('Place Order');
        }
    });
}

function validatePaymentForm(formData) {
    $('.is-invalid').removeClass('is-invalid');

    let isValid = true;

    if (!formData.firstName.trim()) {
        $('#first-name').addClass('is-invalid');
        isValid = false;
    }

    if (!formData.lastName.trim()) {
        $('#last-name').addClass('is-invalid');
        isValid = false;
    }

    const ccNum = formData.creditCardNumber.replace(/\D/g, '');
    if (!ccNum || ccNum.length < 15 || ccNum.length > 16) {
        $('#credit-card').addClass('is-invalid');
        isValid = false;
    }

    const expDateRegex = /^(0[1-9]|1[0-2])\/([0-9]{2})$/;
    if (!expDateRegex.test(formData.expirationDate)) {
        $('#expiration-date').addClass('is-invalid');
        isValid = false;
    } else {
        const parts = formData.expirationDate.split('/');
        const month = parseInt(parts[0], 10);
        const year = parseInt('20' + parts[1], 10);

        const now = new Date();
        const currentYear = now.getFullYear();
        const currentMonth = now.getMonth() + 1;

        if (year < currentYear || (year === currentYear && month < currentMonth)) {
            $('#expiration-date').addClass('is-invalid');
            showMessage('Credit card is expired', 'error');
            isValid = false;
        }
    }

    if (!isValid) {
        showMessage('Please correct the errors in the form', 'error');
    }

    return isValid;
}

function showMessage(message, type) {
    const alertClass = type === 'error' ? 'alert-danger' : 'alert-success';
    $('#payment-status').html(`
        <div class="alert ${alertClass}" role="alert">
            ${message}
        </div>
    `);
}

$("#back-to-list").click(function() {
    window.location.href = "movie-list.html";
});