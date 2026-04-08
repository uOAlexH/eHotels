<div id="page-customers" class="page">
    <h2>Customers</h2>

    <h3>Add Customer</h3>
    <div class="form-row">
        <label>Full Name:</label>
        <input type="text" id="cust-name">
    </div>
    <div class="form-row">
        <label>Street Address:</label>
        <input type="text" id="cust-street">
    </div>
    <div class="form-row">
        <label>City:</label>
        <input type="text" id="cust-city">
    </div>
    <div class="form-row">
        <label>State/Province:</label>
        <input type="text" id="cust-state">
    </div>
    <div class="form-row">
        <label>Country:</label>
        <input type="text" id="cust-country">
    </div>
    <div class="form-row">
        <label>ID Type:</label>
        <select id="cust-idtype">
            <option value="SSN">SSN</option>
            <option value="SIN">SIN</option>
            <option value="DriverLicense">Driver's License</option>
            <option value="Passport">Passport</option>
        </select>
    </div>
    <button onclick="createCustomer()">Save</button>
    <button onclick="cancelEditCustomer()">Cancel</button>
    <div id="customer-msg"></div>

    <hr>
    <h3>All Customers</h3>
    <button onclick="loadCustomers()">Refresh</button>
    <div id="customers-list"></div>
</div>
