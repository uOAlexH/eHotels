<div id="page-rooms" class="page">
    <h2>Rooms</h2>

    <h3>Add Room</h3>
    <div class="form-row">
        <label>Hotel:</label>
        <select id="room-hotel"></select>
    </div>
    <div class="form-row">
        <label>Room Number:</label>
        <input type="number" id="room-number" min="1">
    </div>
    <div class="form-row">
        <label>Price ($):</label>
        <input type="number" id="room-price" min="0" step="0.01">
    </div>
    <div class="form-row">
        <label>Capacity:</label>
        <input type="number" id="room-capacity" min="1">
    </div>
    <div class="form-row">
        <label>Sea View:</label>
        <select id="room-sea">
            <option value="false">No</option>
            <option value="true">Yes</option>
        </select>
    </div>
    <div class="form-row">
        <label>Mountain View:</label>
        <select id="room-mountain">
            <option value="false">No</option>
            <option value="true">Yes</option>
        </select>
    </div>
    <div class="form-row">
        <label>Extendable:</label>
        <select id="room-extendable">
            <option value="false">No</option>
            <option value="true">Yes</option>
        </select>
    </div>
    <div class="form-row">
        <label>Problem Notes:</label>
        <input type="text" id="room-problems" placeholder="Leave blank if none">
    </div>
    <button onclick="createRoom()">Save</button>
    <button onclick="cancelEditRoom()">Cancel</button>
    <div id="room-msg"></div>

    <hr>
    <h3>All Rooms</h3>

    <div class="form-row">
        <label>Filter by Hotel:</label>
        <select id="room-filter-hotel" onchange="loadRooms()">
            <option value="">All Hotels</option>
        </select>
    </div>

    <div id="rooms-list"></div>
</div>
