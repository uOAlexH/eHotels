function loadRentings() {
    var custId = document.getElementById('rentings-filter-customer').value;
    var params = custId ? '?customerId=' + custId : '';
    fetch('/eHotel/api/renting' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('rentings-list');
            if (data.length === 0) {
                div.innerHTML = '<p>No rentings.</p>';
                return;
            }
            var html = '<table>';
            html += '<tr><th>ID</th><th>Customer</th><th>Hotel</th><th>Room</th>';
            html += '<th>Employee</th><th>Source</th><th>Start</th><th>End</th>';
            html += '<th>Charges</th><th>Status</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var r = data[i];
                var source = r.bookingId ? 'Booking #' + r.bookingId : 'Walk-in';
                html += '<tr>';
                html += '<td>' + r.rentingId + '</td>';
                html += '<td>' + r.customerName + ' (' + r.customerId + ')</td>';
                html += '<td>' + (r.hotelName || r.hotelId) + '</td>';
                html += '<td>' + r.roomNumber + '</td>';
                html += '<td>' + r.employeeName + '</td>';
                html += '<td>' + source + '</td>';
                html += '<td>' + r.startDate + '</td>';
                html += '<td>' + r.endDate + '</td>';
                html += '<td>$' + r.outstandingCharges.toFixed(2) + '</td>';
                html += '<td>' + r.rentingStatus + '</td>';
                if (r.rentingStatus === 'checkedIn') {
                    html += '<td><button onclick="doCheckOut(' + r.rentingId + ')">Check Out</button></td>';
                } else {
                    html += '<td>-</td>';
                }
                html += '</tr>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function doCheckOut(rentingId) {
    fetch('/eHotel/api/renting?action=checkout&rentingId=' + rentingId, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function() { loadRentings(); });
}
