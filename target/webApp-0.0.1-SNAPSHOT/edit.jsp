<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Edit Page</title>
</head>
<body>
	<h1 style="color:red; text-align: center; background-color:black;" >Fire Spotters</h1>
	<h3>
		<a href="ControllerServlet">Go Home</a>
	</h3>
	<div class="update form">
		<h3>Update a Sighting Location from our Records: </h3>
			<form action="ControllerServlet" method="post">
				<input type="hidden" name="operation" value="update">
				<div class= "form-group">
					<label>Sighted By: </label>
					<input name= "sightedBy" type="text" class="form-control" placeholder="Firstname Lastname" required>
				</div>
				<div class= "form-group">
					<label>Time of the Sighting: </label>
					<input name="time" type="text" class="form-control" placeholder="12:00:00" required>
				</div>
				<div class= "form-group">
					<label>Date of the Sighting: </label>
					<input name="date" type="date" class="form-control" required>
				</div>
				<div class= "form-group">
					<label>Set <b>new</b> city or town: </label>
					<input name="nearestTown" type="text" class="form-control" placeholder="Enter New City Name">
				</div>
				<button type="submit" class="btn btn-primary">Update</button>
			</form>
			<c:if test="${formSubmittedUpdate}">
				<c:if test="${not empty errorMessageUpdate}">
    				<p style="color: red;"><b>${errorMessageUpdate}</b></p>
				</c:if>
			</c:if>
	</div>
	<div class="delete form">
			<h3>Delete a Sighting from our Records: </h3>
			<form action="ControllerServlet" method="post">
				<input type="hidden" name="operation" value="delete">
				<div class= "form-group">
					<label>Sighted By: </label>
					<input name= "sightedBy" type="text" class="form-control" placeholder="Firstname Lastname" required>
				</div>
				<div class= "form-group">
					<label>Time of the Sighting: </label>
					<input name="time" type="text" class="form-control" placeholder="12:00:00" required>
				</div>
				<div class= "form-group">
					<label>Date of the Sighting: </label>
					<input name="date" type="date" class="form-control" required>
				</div>
				<button type="submit" class="btn btn-primary">Delete</button>
			</form>
			<c:if test="${formSubmittedDelete}">
				<c:if test="${not empty errorMessageDelete}">
    				<p style="color: red;"><b>${errorMessageDelete}</b></p>
				</c:if>
			</c:if>
	</div>
	    <h3 style=" color: red; text-align: center; background-color:black;">All Editable Records</h3>
	<form action="ControllerServlet" method="get">
		<div class="all sightings">
        	<c:forEach var="sighting" items="${sightings}">
            	<p><b>Status:</b> ${sighting.displayCurrentStatus} <b>Nearest Town:</b> ${sighting.nearestTown} <b>Sighted by:</b> ${sighting.sightedBy} <b>Estimated size:</b> ${sighting.size} acres <b>Time:</b> ${sighting.time} <b>Date:</b> ${sighting.date}</p>
        	</c:forEach>
    	</div>
	</form>
   
</body>
</html>