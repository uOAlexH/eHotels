function processPayment() {
    var params = buildParams({
        rentingId: document.getElementById('pay-renting').value,
        amount:    document.getElementById('pay-amount').value
    });
    fetch('/eHotel/api/payment' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('payment-msg', 'Error: ' + data.error, true);
            } else {
                showMsg('payment-msg', 'Paid! Remaining: $' + data.remainingCharges.toFixed(2), false);
            }
        });
}
