function loadView(viewName) {
    fetch('/eHotel/api/views?view=' + viewName)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var divId = 'view-' + viewName.replace('_', '-');
            var div = document.getElementById(divId);
            var html = '<table>';

            if (viewName === 'available_rooms') {
                html += '<tr><th>City</th><th>State</th><th>Country</th><th>Available Rooms</th></tr>';
                for (var i = 0; i < data.length; i++) {
                    html += '<tr>';
                    html += '<td>' + data[i].city + '</td>';
                    html += '<td>' + data[i].state + '</td>';
                    html += '<td>' + data[i].country + '</td>';
                    html += '<td>' + data[i].availableRooms + '</td>';
                    html += '</tr>';
                }
            }

            if (viewName === 'hotel_capacity') {
                html += '<tr><th>Hotel</th><th>Chain</th><th>City</th>';
                html += '<th>Stars</th><th>Rooms</th><th>Total Capacity</th></tr>';
                for (var i = 0; i < data.length; i++) {
                    html += '<tr>';
                    html += '<td>' + data[i].hotelName + '</td>';
                    html += '<td>' + data[i].chainName + '</td>';
                    html += '<td>' + data[i].city + '</td>';
                    html += '<td>' + data[i].category + '</td>';
                    html += '<td>' + data[i].totalRooms + '</td>';
                    html += '<td>' + data[i].totalCapacity + '</td>';
                    html += '</tr>';
                }
            }

            html += '</table>';
            div.innerHTML = html;
        });
}
