function createHotel() {
    var params = buildParams({
        chainId:        document.getElementById('hotel-chain').value,
        name:           document.getElementById('hotel-name').value,
        streetAddress:  document.getElementById('hotel-street').value,
        city:           document.getElementById('hotel-city').value,
        state:          document.getElementById('hotel-state').value,
        country:        document.getElementById('hotel-country').value,
        category:       document.getElementById('hotel-category').value
    });
    fetch('/eHotel/api/hotel' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('hotel-msg', 'Error: ' + data.error, true);
            } else {
                showMsg('hotel-msg', 'Hotel created! ID: ' + data.hotelId, false);
                loadHotels();
            }
        });
}

function loadHotels() {
    var city = document.getElementById('hotel-filter-city').value;
    var params = city ? '?city=' + encodeURIComponent(city) : '';
    fetch('/eHotel/api/hotel' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('hotels-list');
            var html = '<table>';
            html += '<tr><th>ID</th><th>Chain</th><th>Name</th>';
            html += '<th>City</th><th>Stars</th><th>Manager</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var h = data[i];
                html += '<tr>';
                html += '<td>' + h.hotelId + '</td>';
                html += '<td>' + h.chainName + '</td>';
                html += '<td>' + h.name + '</td>';
                html += '<td>' + h.city + ', ' + h.state + '</td>';
                html += '<td>' + h.category + '</td>';
                html += '<td>' + (h.managerName || 'None') + '</td>';
                html += '<td><button onclick="deleteHotel(' + h.hotelId + ')">Delete</button></td>';
                html += '</tr>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function deleteHotel(id) {
    if (!confirm('Delete hotel ' + id + ' and all its rooms?')) return;
    fetch('/eHotel/api/hotel?action=delete&id=' + id)
        .then(function(r) { return r.json(); })
        .then(function() { loadHotels(); });
}
