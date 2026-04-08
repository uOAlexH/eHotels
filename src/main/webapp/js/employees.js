
function createEmployee() {
    var params = buildParams({
        hotelId:        document.getElementById('emp-hotel').value,
        fullName:       document.getElementById('emp-name').value,
        streetAddress:  document.getElementById('emp-street').value,
        city:           document.getElementById('emp-city').value,
        state:          document.getElementById('emp-state').value,
        country:        document.getElementById('emp-country').value,
        ssnSin:         document.getElementById('emp-ssn').value
    });

    // If we're editing, add action=update and the customer ID
    if (editingEmployeeId !== null) {
        params += '&action=update&employeeId=' + editingEmployeeId;
    }

    fetch('/eHotel/api/employee' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('employee-msg', 'Error: ' + data.error, true);
            }  else if (editingEmployeeId !== null) {
                showMsg('employee-msg', 'Employee updated!', false);
                cancelEditEmployee();
                loadEmployees();
            }else {
                showMsg('employee-msg', 'Employee created! ID: ' + data.employeeId, false);
                loadEmployees();
            }
        });
}

function loadEmployees() {
    var hotelId = document.getElementById('emp-filter-hotel').value;
    var params = hotelId ? '?hotelId=' + hotelId : '';

    fetch('/eHotel/api/employee' + params)
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('employees-list');
            var html = '<table>';
            html += '<tr><th>ID</th><th>Name</th><th>Hotel</th>';
            html += '<th>Address</th><th>SSN/SIN</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var e = data[i];
                html += '<tr>';
                html += '<td>' + e.employeeId + '</td>';
                html += '<td>' + e.fullName + '</td>';
                html += '<td>' + e.hotelName + ' (' + e.hotelId + ')</td>';
                html += '<td>' + e.streetAddress + ', ' + e.city + '</td>';
                html += '<td>' + e.ssnSin + '</td>';
                html += '<td>';
                html += '<button onclick="editEmployee(' + e.employeeId + ',' + e.hotelId + ',\'' + escapeForJs(e.fullName) + '\',\'' + escapeForJs(e.streetAddress) + '\',\'' + escapeForJs(e.city) + '\',\'' + escapeForJs(e.state) + '\',\'' + escapeForJs(e.country) + '\',\'' + escapeForJs(e.ssnSin) + '\')">Edit</button> ';                html += '<button onclick="deleteEmployee(' + e.employeeId + ')">Delete</button>';
                html += '</td>';
                html += '</tr>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function deleteEmployee(id) {
    if (!confirm('Delete employee ' + id + '?')) return;
    fetch('/eHotel/api/employee?action=delete&id=' + id)
        .then(function(r) { return r.json(); })
        .then(function() { loadEmployees(); });
}


// Tracks which customer we're editing (null = creating new)
var editingEmployeeId = null;
function editEmployee(id, hotelId, name, street, city, state, country, ssnSin) {
    editingEmployeeId = id;
    document.getElementById('emp-hotel').value = hotelId;
    document.getElementById('emp-name').value = name;
    document.getElementById('emp-street').value = street;
    document.getElementById('emp-city').value = city;
    document.getElementById('emp-state').value = state;
    document.getElementById('emp-country').value = country;
    document.getElementById('emp-ssn').value = ssnSin;
    showMsg('employee-msg', 'Editing employee ' + id + '. Click Save to update, or Cancel to stop editing.', false);
}

function cancelEditEmployee() {
    editingEmployeeId = null;
    document.getElementById('emp-hotel').value = '';
    document.getElementById('emp-name').value = '';
    document.getElementById('emp-street').value = '';
    document.getElementById('emp-city').value = '';
    document.getElementById('emp-state').value = '';
    document.getElementById('emp-country').value = '';
    document.getElementById('emp-ssn').value = '';
    document.getElementById('employee-msg').innerHTML = '';
}

// Helper to escape quotes for inline JS strings
function escapeForJs(s) {
    if (!s) return '';
    return s.replace(/\\/g, '\\\\').replace(/'/g, "\\'");
}