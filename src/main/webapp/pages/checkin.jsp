<div id="page-checkin" class="page">
    <h2>Check-In / Walk-In</h2>

    <h3>Check-In (Booking to Renting)</h3>
    <div class="form-row">
        <label>Booking ID:</label>
        <input type="number" id="checkin-booking" min="1">
    </div>
    <div class="form-row">
        <label>Employee ID:</label>
        <input type="number" id="checkin-employee" min="1">
    </div>
    <button onclick="doCheckIn()">Check In</button>
    <div id="checkin-msg"></div>

    <hr>
    <h3>Walk-In (No Booking)</h3>
    <div class="form-row">
        <label>Customer ID:</label>
        <input type="number" id="walkin-customer" min="1">
    </div>
    <div class="form-row">
        <label>Hotel ID:</label>
        <input type="number" id="walkin-hotel" min="1">
    </div>
    <div class="form-row">
        <label>Room Number:</label>
        <input type="number" id="walkin-room" min="1">
    </div>
    <div class="form-row">
        <label>Employee ID:</label>
        <input type="number" id="walkin-employee" min="1">
    </div>
    <div class="form-row">
        <label>Start Date:</label>
        <input type="date" id="walkin-start">
    </div>
    <div class="form-row">
        <label>End Date:</label>
        <input type="date" id="walkin-end">
    </div>
    <button onclick="doWalkIn()">Create Walk-In</button>
    <div id="walkin-msg"></div>
</div>
