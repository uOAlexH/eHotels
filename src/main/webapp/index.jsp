<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>eHotel Management System</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>

<h1>eHotel Management System</h1>

<!-- ==================== NAVIGATION ==================== -->
<div class="nav">
    <a onclick="showPage('search')">Search Rooms</a>
    <a onclick="showPage('bookings')">Bookings</a>
    <a onclick="showPage('checkin')">Check-In / Walk-In</a>
    <a onclick="showPage('rentings')">Rentings</a>
    <a onclick="showPage('payment')">Payment</a>
    <a onclick="showPage('customers')">Customers</a>
    <a onclick="showPage('employees')">Employees</a>
    <a onclick="showPage('hotels')">Hotels</a>
    <a onclick="showPage('rooms')">Rooms</a>
    <a onclick="showPage('views')">Views</a>
</div>


<%@ include file="pages/search.jsp" %>
<%@ include file="pages/bookings.jsp" %>
<%@ include file="pages/checkin.jsp" %>
<%@ include file="pages/rentings.jsp" %>
<%@ include file="pages/payment.jsp" %>
<%@ include file="pages/customers.jsp" %>
<%@ include file="pages/employees.jsp" %>
<%@ include file="pages/hotels.jsp" %>
<%@ include file="pages/rooms.jsp" %>
<%@ include file="pages/views.jsp" %>


<!-- ==================== JAVASCRIPT ==================== -->

<script src="js/helpers.js"></script>
<script src="js/navigation.js"></script>
<script src="js/search.js"></script>
<script src="js/bookings.js"></script>
<script src="js/checkin.js"></script>
<script src="js/rentings.js"></script>
<script src="js/payment.js"></script>
<script src="js/customers.js"></script>
<script src="js/employees.js"></script>
<script src="js/hotels.js"></script>
<script src="js/rooms.js"></script>
<script src="js/views.js"></script>
<script src="js/init.js"></script>

</body>
</html>
