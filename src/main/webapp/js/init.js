// When the page first loads, we ask the server for the list
// of cities, chains, and hotels so we can fill the dropdowns.

window.onload = function() {
    // Load cities
    fetch('/eHotel/api/dropdown-data?type=cities')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var sel = document.getElementById('search-city');
            for (var i = 0; i < data.length; i++) {
                var opt = document.createElement('option');
                opt.value = data[i].city;
                opt.textContent = data[i].city + ', ' + data[i].state;
                sel.appendChild(opt);
            }

            var selHotelFilter = document.getElementById('hotel-filter-city');
            for (var i = 0; i < data.length; i++) {
                var opt = document.createElement('option');
                opt.value = data[i].city;
                opt.textContent = data[i].city + ', ' + data[i].state;
                selHotelFilter.appendChild(opt);
            }
        });

    // Load chains
    fetch('/eHotel/api/dropdown-data?type=chains')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var selSearch = document.getElementById('search-chain');
            var selHotel = document.getElementById('hotel-chain');
            for (var i = 0; i < data.length; i++) {
                // Add to search dropdown
                var opt1 = document.createElement('option');
                opt1.value = data[i].chainId;
                opt1.textContent = data[i].name;
                selSearch.appendChild(opt1);
                // Add to hotel form dropdown
                var opt2 = document.createElement('option');
                opt2.value = data[i].chainId;
                opt2.textContent = data[i].name;
                selHotel.appendChild(opt2);
            }

        });

    // Load hotels (for employee, room, and room-filter dropdowns)
    fetch('/eHotel/api/dropdown-data?type=hotels')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var selEmp = document.getElementById('emp-hotel');
            var selRoom = document.getElementById('room-hotel');
            var selFilter = document.getElementById('room-filter-hotel');
            var selEmpFilter = document.getElementById('emp-filter-hotel');

            for (var i = 0; i < data.length; i++) {
                var label = data[i].name + ' (' + data[i].city + ')';

                var opt1 = document.createElement('option');
                opt1.value = data[i].hotelId;
                opt1.textContent = label;
                selEmp.appendChild(opt1);

                var opt2 = document.createElement('option');
                opt2.value = data[i].hotelId;
                opt2.textContent = label;
                selRoom.appendChild(opt2);

                var opt3 = document.createElement('option');
                opt3.value = data[i].hotelId;
                opt3.textContent = label;
                selFilter.appendChild(opt3);

                var opt4 = document.createElement('option');
                opt4.value = data[i].hotelId;
                opt4.textContent = label;
                selEmpFilter.appendChild(opt4);
            }

        });
};
