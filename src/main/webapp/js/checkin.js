function doCheckIn() {
    var params = buildParams({
        action:     'checkin',
        bookingId:  document.getElementById('checkin-booking').value,
        employeeId: document.getElementById('checkin-employee').value
    });
    fetch('/eHotel/api/renting' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('checkin-msg', 'Error: ' + data.error, true);
            } else {
                showMsg('checkin-msg', 'Check-in done! Renting ID: ' + data.rentingId, false);
            }
        });
}

function doWalkIn() {
    var params = buildParams({
        action:     'walkin',
        customerId: document.getElementById('walkin-customer').value,
        hotelId:    document.getElementById('walkin-hotel').value,
        roomNumber: document.getElementById('walkin-room').value,
        employeeId: document.getElementById('walkin-employee').value,
        startDate:  document.getElementById('walkin-start').value,
        endDate:    document.getElementById('walkin-end').value
    });
    fetch('/eHotel/api/renting' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('walkin-msg', 'Error: ' + data.error, true);
            } else {
                showMsg('walkin-msg', 'Walk-in created! Renting ID: ' + data.rentingId, false);
            }
        });
}
