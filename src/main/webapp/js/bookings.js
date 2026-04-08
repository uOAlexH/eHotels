function createBooking() {
    var params = buildParams({
        customerId: document.getElementById('book-customer').value,
        hotelId:    document.getElementById('book-hotel').value,
        roomNumber: document.getElementById('book-room').value,
        startDate:  document.getElementById('book-start').value,
        endDate:    document.getElementById('book-end').value
    });

    fetch('/eHotel/api/booking' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('booking-msg', 'Error: ' + data.error, true);
            } else {
                showMsg('booking-msg', 'Booking created! ID: ' + data.bookingId, false);
                loadBookings();
            }
        });
}

function loadBookings() {
    var custId = document.getElementById('bookings-filter-customer').value;
    var params = custId ? '?customerId=' + custId : '';
    fetch('/eHotel/api/booking' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('bookings-list');
            if (data.length === 0) {
                div.innerHTML = '<p>No bookings.</p>';
                return;
            }
            var html = '<table>';
            html += '<tr><th>ID</th><th>Customer</th><th>Hotel</th><th>Room</th>';
            html += '<th>Start</th><th>End</th><th>Status</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var b = data[i];
                html += '<tr>';
                html += '<td>' + b.bookingId + '</td>';
                html += '<td>' + b.customerName + ' (' + b.customerId + ')</td>';
                html += '<td>' + (b.hotelName || b.hotelId) + '</td>';
                html += '<td>' + b.roomNumber + '</td>';
                html += '<td>' + b.startDate + '</td>';
                html += '<td>' + b.endDate + '</td>';
                html += '<td>' + b.bookingStatus + '</td>';
                html += '<td><button onclick="deleteBooking(' + b.bookingId + ')">Delete</button></td>';
                html += '</tr>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function deleteBooking(id) {
    if (!confirm('Delete booking ' + id + '?')) return;
    fetch('/eHotel/api/booking?action=delete&id=' + id)
        .then(function(r) { return r.json(); })
        .then(function() { loadBookings(); });
}
