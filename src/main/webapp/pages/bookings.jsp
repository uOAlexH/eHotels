<div id="page-bookings" class="page">
    <h2>Bookings</h2>



    <h3>Create Booking</h3>
    <div class="form-row">
        <label>Customer ID:</label>
        <input type="number" id="book-customer" min="1">
    </div>
    <div class="form-row">
        <label>Hotel ID:</label>
        <input type="number" id="book-hotel" min="1">
    </div>
    <div class="form-row">
        <label>Room Number:</label>
        <input type="number" id="book-room" min="1">
    </div>
    <div class="form-row">
        <label>Start Date:</label>
        <input type="date" id="book-start">
    </div>
    <div class="form-row">
        <label>End Date:</label>
        <input type="date" id="book-end">
    </div>

    <button onclick="createBooking()">Create Booking</button>
    <div id="booking-msg"></div>

    <hr>
    <h3>All Bookings</h3>

    <div class="form-row">
        <label>Filter by Customer ID:</label>
        <input type="number" id="bookings-filter-customer" min="1" placeholder="All">
    </div>

    <button onclick="loadBookings()">Refresh</button>
    <div id="bookings-list"></div>


</div>
