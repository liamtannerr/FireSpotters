<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Search Page</title>
</head>
<body>

	<h1 style="color:red; text-align: center; background-color:black;" >Fire Spotters</h1>
	<h3>
		<a href="ControllerServlet">Go Home</a>
	</h3>
	<div class="search form">
		<h3>Search for Someone in our Records: </h3>
			<form action="ControllerServlet" method="get">
					<label>Search a name: </label>
					<input type="hidden" name="operation" value="search">
					<input name= "sightedBy" type="text" class="form-control" placeholder="Firstname Lastname">
					<button type="submit" class="btn btn-primary">Search</button>	
			</form>
			<c:if test="${not empty errorMessageSearch}">
    			<p style="color: red;"><b>${errorMessageSearch}</b></p>
			</c:if>
	
	</div>
	<div class = "searched sightings">
		<h3>Search Results: </h3>
		<p style="color: green;">  <b>${searchResultsSize}</b></p>
		<p style="color: red;">  <b>${searchResultsEmpty}</b></p>
		<c:forEach var = "searchedSighting" items = "${searchedSightings}">
			<p><b>Status:</b> ${searchedSighting.displayCurrentStatus} <b>Nearest Town:</b> ${searchedSighting.nearestTown} <b>Sighted by:</b> ${searchedSighting.sightedBy} <b>Estimated size:</b> ${searchedSighting.size} acres <b>Time:</b> ${searchedSighting.time} <b>Date:</b> ${searchedSighting.date}</p>
		</c:forEach>
	
	</div>

</body>
</html>