<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Fire Spotters Home</title>
</head>
<body>
    <h1 style="color:red; text-align: center; background-color:black;">Fire Spotters</h1>
    <div style="background-image: url('images/fire.jpeg');
            background-size: cover;
            background-position: center;
            padding: 40px;
            text-align: center;
            color: white;">
        <h2 style="text-align: center; color: white;">Welcome to Fire Spotters!</h2>
        <h2 >Would you like to:</h2>
         <h3>
            <a href="search.jsp"><b>Search for a sighting</b></a>
        </h3>
        <h3>
            <a href="ControllerServlet?operation=edit"><b>Edit our records</b></a>
        </h3>
        <h3>
            <a href="insert.jsp"><b>Log a sighting</b></a>
        </h3>

    </div>
    <h3 style=" color: red; text-align: center; background-color:black;">All Sightings</h3>
    <div class="all sightings">
        <c:forEach var="sighting" items="${sightings}">
            <p><b>Status:</b> ${sighting.displayCurrentStatus} <b>Nearest Town:</b> ${sighting.nearestTown} <b>Sighted by:</b> ${sighting.sightedBy} <b>Estimated size:</b> ${sighting.size} acres <b>Time:</b> ${sighting.time} <b>Date:</b> ${sighting.date}</p>
        </c:forEach>
    </div>
</body>
</html>