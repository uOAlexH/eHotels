function searchRooms() {
    var params = buildParams({
        startDate:  document.getElementById('search-start').value,
        endDate:    document.getElementById('search-end').value,
        city:       document.getElementById('search-city').value,
        chainId:    document.getElementById('search-chain').value,
        category:   document.getElementById('search-category').value,
        capacity:   document.getElementById('search-capacity').value,
        maxPrice:   document.getElementById('search-price').value,
        minRooms:   document.getElementById('search-minrooms').value
    });

    fetch('/eHotel/api/search-rooms' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('search-results');

            if (data.length === 0) {
                div.innerHTML = '<p>No rooms found.</p>';
                return;
            }

            var html = '<p>' + data.length + ' room(s) found:</p>';
            html += '<table>';
            html += '<tr><th>Hotel</th><th>Chain</th><th>City</th><th>Stars</th>';
            html += '<th>Room #</th><th>Capacity</th><th>Price</th>';
            html += '<th>Sea View</th><th>Mtn View</th><th>Extendable</th><th>Notes</th></tr>';

            for (var i = 0; i < data.length; i++) {
                var r = data[i];
                html += '<tr>';
                html += '<td>' + r.hotelName + '</td>';
                html += '<td>' + r.chainName + '</td>';
                html += '<td>' + r.city + ', ' + r.state + '</td>';
                html += '<td>' + r.category + '</td>';
                html += '<td>' + r.roomNumber + '</td>';
                html += '<td>' + r.capacity + '</td>';
                html += '<td>$' + r.price.toFixed(2) + '</td>';
                html += '<td>' + (r.seaView ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.mountainView ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.extendable ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.problemNotes || '-') + '</td>';
                html += '</tr>';
            }

            html += '</table>';
            div.innerHTML = html;
        });
}
