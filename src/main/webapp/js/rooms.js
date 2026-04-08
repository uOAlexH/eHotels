function createRoom() {
    var params = buildParams({
        hotelId:        document.getElementById('room-hotel').value,
        roomNumber:     document.getElementById('room-number').value,
        price:          document.getElementById('room-price').value,
        capacity:       document.getElementById('room-capacity').value,
        seaView:        document.getElementById('room-sea').value,
        mountainView:   document.getElementById('room-mountain').value,
        extendable:     document.getElementById('room-extendable').value,
        problemNotes:   document.getElementById('room-problems').value
    });

    if (editingRoomHotelId !== null) {
        params += '&action=update';
    }

    fetch('/eHotel/api/room' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('room-msg', 'Error: ' + data.error, true);
            } else if (editingRoomHotelId !== null) {
                showMsg('room-msg', 'Room updated!', false);
                cancelEditRoom();
                loadRooms();
            } else {
                showMsg('room-msg', 'Room created!', false);
                loadRooms();
            }
        });
}

function loadRooms() {
    var hotelId = document.getElementById('room-filter-hotel').value;
    var params = hotelId ? '?hotelId=' + hotelId : '';

    fetch('/eHotel/api/room' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('rooms-list');
            var html = '<table>';
            html += '<tr><th>Hotel</th><th>Room #</th><th>Price</th><th>Capacity</th>';
            html += '<th>Sea</th><th>Mtn</th><th>Ext</th><th>Problems</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var r = data[i];
                html += '<tr>';
                html += '<td>' + r.hotelName + ' (' + r.hotelId + ')</td>';
                html += '<td>' + r.roomNumber + '</td>';
                html += '<td>$' + r.price.toFixed(2) + '</td>';
                html += '<td>' + r.capacity + '</td>';
                html += '<td>' + (r.seaView ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.mountainView ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.extendable ? 'Yes' : 'No') + '</td>';
                html += '<td>' + (r.problemNotes || '-') + '</td>';
                html += '<td><button onclick="editRoom(' + r.hotelId + ',' + r.roomNumber + ',' + r.price + ',' + r.capacity + ',' + r.seaView + ',' + r.mountainView + ',' + r.extendable + ',\'' + escapeForJs(r.problemNotes) + '\')">Edit</button> ';
                html += '<button onclick="deleteRoom(' + r.hotelId + ',' + r.roomNumber + ')">Delete</button></td>';
                html += '</tr>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function deleteRoom(hotelId, roomNumber) {
    if (!confirm('Delete room ' + roomNumber + ' at hotel ' + hotelId + '?')) return;
    fetch('/eHotel/api/room?action=delete&hotelId=' + hotelId + '&roomNumber=' + roomNumber)
        .then(function(r) { return r.json(); })
        .then(function() { loadRooms(); });
}

var editingRoomHotelId = null;
var editingRoomNumber = null;

function editRoom(hotelId, roomNumber, price, capacity, seaView, mountainView, extendable, problemNotes) {
    editingRoomHotelId = hotelId;
    editingRoomNumber = roomNumber;
    document.getElementById('room-hotel').value = hotelId;
    document.getElementById('room-number').value = roomNumber;
    document.getElementById('room-price').value = price;
    document.getElementById('room-capacity').value = capacity;
    document.getElementById('room-sea').value = String(seaView);
    document.getElementById('room-mountain').value = String(mountainView);
    document.getElementById('room-extendable').value = String(extendable);
    document.getElementById('room-problems').value = problemNotes || '';
    showMsg('room-msg', 'Editing room ' + roomNumber + ' at hotel ' + hotelId + '. Click Save to update, or Cancel to stop editing.', false);
}

function cancelEditRoom() {
    editingRoomHotelId = null;
    editingRoomNumber = null;
    document.getElementById('room-hotel').value = '';
    document.getElementById('room-number').value = '';
    document.getElementById('room-price').value = '';
    document.getElementById('room-capacity').value = '';
    document.getElementById('room-sea').value = 'false';
    document.getElementById('room-mountain').value = 'false';
    document.getElementById('room-extendable').value = 'false';
    document.getElementById('room-problems').value = '';
    document.getElementById('room-msg').className = '';
    document.getElementById('room-msg').innerHTML = '';
}