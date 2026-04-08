<div id="page-employees" class="page">
    <h2>Employees</h2>

    <h3>Add Employee</h3>
    <div class="form-row">
        <label>Hotel:</label>
        <select id="emp-hotel"></select>
    </div>
    <div class="form-row">
        <label>Full Name:</label>
        <input type="text" id="emp-name">
    </div>
    <div class="form-row">
        <label>Street Address:</label>
        <input type="text" id="emp-street">
    </div>
    <div class="form-row">
        <label>City:</label>
        <input type="text" id="emp-city">
    </div>
    <div class="form-row">
        <label>State/Province:</label>
        <input type="text" id="emp-state">
    </div>
    <div class="form-row">
        <label>Country:</label>
        <input type="text" id="emp-country">
    </div>
    <div class="form-row">
        <label>SSN/SIN:</label>
        <input type="text" id="emp-ssn" maxlength="9">
    </div>
    <button onclick="createEmployee()">Save</button>
    <button onclick="cancelEditEmployee()">Cancel</button>
    <div id="employee-msg"></div>

    <hr>
    <h3>All Employees</h3>

    <div class="form-row">
        <label>Filter by Hotel:</label>
        <select id="emp-filter-hotel" onchange="loadEmployees()">
            <option value="">All Hotels</option>
        </select>
    </div>

    <div id="employees-list"></div>

</div>
