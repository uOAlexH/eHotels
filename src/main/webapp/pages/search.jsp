<div id="page-search" class="page active">
    <h2>Search Available Rooms</h2>

    <div class="form-row">
        <label for="search-start">Start Date:</label>
        <input type="date" id="search-start">
    </div>
    <div class="form-row">
        <label for="search-end">End Date:</label>
        <input type="date" id="search-end">
    </div>
    <div class="form-row">
        <label for="search-city">City:</label>
        <select id="search-city"><option value="">Any</option></select>
    </div>
    <div class="form-row">
        <label for="search-chain">Hotel Chain:</label>
        <select id="search-chain"><option value="">Any</option></select>
    </div>
    <div class="form-row">
        <label for="search-category">Category (Stars):</label>
        <select id="search-category">
            <option value="">Any</option>
            <option value="1">1</option>
            <option value="2">2</option>
            <option value="3">3</option>
            <option value="4">4</option>
            <option value="5">5</option>
        </select>
    </div>
    <div class="form-row">
        <label for="search-capacity">Min Capacity:</label>
        <input type="number" id="search-capacity" min="1" placeholder="Any">
    </div>
    <div class="form-row">
        <label for="search-price">Max Price ($):</label>
        <input type="number" id="search-price" min="0" placeholder="Any">
    </div>
    <div class="form-row">
        <label for="search-minrooms">Min Rooms in Hotel:</label>
        <input type="number" id="search-minrooms" min="1" placeholder="Any">
    </div>

    <br>
    <button onclick="searchRooms()">Search</button>
    <div id="search-results"></div>
</div>
