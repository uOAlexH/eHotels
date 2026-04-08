<div id="page-payment" class="page">
    <h2>Process Payment</h2>
    <div class="form-row">
        <label>Renting ID:</label>
        <input type="number" id="pay-renting" min="1">
    </div>
    <div class="form-row">
        <label>Amount ($):</label>
        <input type="number" id="pay-amount" min="0" step="0.01">
    </div>
    <button onclick="processPayment()">Pay</button>
    <div id="payment-msg"></div>
</div>
