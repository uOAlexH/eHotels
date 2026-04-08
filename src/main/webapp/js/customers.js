
function createCustomer() {
    var params = buildParams({
        fullName:       document.getElementById('cust-name').value,
        streetAddress:  document.getElementById('cust-street').value,
        city:           document.getElementById('cust-city').value,
        state:          document.getElementById('cust-state').value,
        country:        document.getElementById('cust-country').value,
        idType:         document.getElementById('cust-idtype').value
    });

    // If we're editing, add action=update and the customer ID
    if (editingCustomerId !== null) {
        params += '&action=update&customerId=' + editingCustomerId;
    }

    fetch('/eHotel/api/customer' + params, { method: 'POST' })
        .then(function(r) { return r.json(); })
        .then(function(data) {
            if (data.error) {
                showMsg('customer-msg', 'Error: ' + data.error, true);
            } else if (editingCustomerId !== null) {
                showMsg('customer-msg', 'Customer updated!', false);
                cancelEditCustomer();
                loadCustomers();
            } else {
                showMsg('customer-msg', 'Customer created! ID: ' + data.customerId, false);
                loadCustomers();
            }
        });
}

function loadCustomers() {
    fetch('/eHotel/api/customer')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            var div = document.getElementById('customers-list');
            var html = '<table>';
            html += '<tr><th>ID</th><th>Name</th><th>Address</th>';
            html += '<th>ID Type</th><th>Registered</th><th>Action</th></tr>';
            for (var i = 0; i < data.length; i++) {
                var c = data[i];
                html += '<tr>';
                html += '<td>' + c.customerId + '</td>';
                html += '<td>' + c.fullName + '</td>';
                html += '<td>' + c.streetAddress + ', ' + c.city + ', ' + c.state + '</td>';
                html += '<td>' + c.idType + '</td>';
                html += '<td>' + c.registrationDate + '</td>';
                html += '<td><button onclick="editCustomer(' + c.customerId + ',\'' + escapeForJs(c.fullName) + '\',\'' + escapeForJs(c.streetAddress) + '\',\'' + escapeForJs(c.city) + '\',\'' + escapeForJs(c.state) + '\',\'' + escapeForJs(c.country) + '\',\'' + c.idType + '\')">Edit</button> ';
                html += '<button onclick="deleteCustomer(' + c.customerId + ')">Delete</button></td>';
                html += '</tr>';
                html += '<td>';
            }
            html += '</table>';
            div.innerHTML = html;
        });
}

function deleteCustomer(id) {
    if (!confirm('Delete customer ' + id + '?')) return;
    fetch('/eHotel/api/customer?action=delete&id=' + id)
        .then(function(r) { return r.json(); })
        .then(function() { loadCustomers(); });
}

// Tracks which customer we're editing (null = creating new)
var editingCustomerId = null;

function editCustomer(id, name, street, city, state, country, idType) {
    // Fill the form with existing values
    editingCustomerId = id;
    document.getElementById('cust-name').value = name;
    document.getElementById('cust-street').value = street;
    document.getElementById('cust-city').value = city;
    document.getElementById('cust-state').value = state;
    document.getElementById('cust-country').value = country;
    document.getElementById('cust-idtype').value = idType;
    showMsg('customer-msg', 'Editing customer ' + id + '. Click Save to update, or Cancel to stop editing.', false);
}

function cancelEditCustomer() {
    editingCustomerId = null;
    document.getElementById('cust-name').value = '';
    document.getElementById('cust-street').value = '';
    document.getElementById('cust-city').value = '';
    document.getElementById('cust-state').value = '';
    document.getElementById('cust-country').value = '';
    document.getElementById('customer-msg').className = '';
    document.getElementById('customer-msg').innerHTML = '';
}

// Helper to escape quotes for inline JS strings
function escapeForJs(s) {
    if (!s) return '';
    return s.replace(/\\/g, '\\\\').replace(/'/g, "\\'");
}