
<div id="page-rentings" class="page">

    <h2>Rentings</h2>

    <div class="form-row">
        <label>Filter by Customer ID:</label>
        <input type="number" id="rentings-filter-customer" min="1" placeholder="All">
        <button onclick="loadRentings()">Filter</button>
    </div>

    <button onclick="loadRentings()">Refresh</button>
    <div id="rentings-list"></div>


</div>
