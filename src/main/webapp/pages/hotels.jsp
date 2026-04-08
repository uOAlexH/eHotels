<div id="page-hotels" class="page">
    <h2>Hotels</h2>

    <h3>Add Hotel</h3>
    <div class="form-row">
        <label>Chain:</label>
        <select id="hotel-chain"></select>
    </div>
    <div class="form-row">
        <label>Hotel Name:</label>
        <input type="text" id="hotel-name">
    </div>
    <div class="form-row">
        <label>Street Address:</label>
        <input type="text" id="hotel-street">
    </div>
    <div class="form-row">
        <label>City:</label>
        <input type="text" id="hotel-city">
    </div>
    <div class="form-row">
        <label>State/Province:</label>
        <input type="text" id="hotel-state">
    </div>
    <div class="form-row">
        <label>Country:</label>
        <input type="text" id="hotel-country">
    </div>
    <div class="form-row">
        <label>Category (Stars):</label>
        <select id="hotel-category">
            <option value="1">1</option>
            <option value="2">2</option>
            <option value="3">3</option>
            <option value="4">4</option>
            <option value="5">5</option>
        </select>
    </div>
    <button onclick="createHotel()">Save</button>
    <button onclick="cancelEditHotel()">Cancel</button>
    <div id="hotel-msg"></div>

    <hr>
    <h3>All Hotels</h3>

    <div class="form-row">
        <label>Filter by City:</label>
        <select id="hotel-filter-city" onchange="loadHotels()">
            <option value="">All Cities</option>
        </select>
    </div>

    <div id="hotels-list"></div>
</div>
