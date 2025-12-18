<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert Page</title>
</head>
<body>
	<h1 style="color:red; text-align: center; background-color:black;" >Fire Spotters</h1>
	<h3>
		<a href="ControllerServlet">Go Home</a>
	</h3>
		<div class ="insert form">
			<form action="ControllerServlet" method="post">
				<input type="hidden" name="operation" value="insert">
				<div class= "form-group">
					<label>Nearest city or town: </label>
					<input name="nearestTown" type="text" class="form-control" placeholder="Enter City Name" required>
			
				</div>
				<div class= "form-group">
					<label>Your name: </label>
					<input name= "sightedBy" type="text" class="form-control" placeholder="Firstname Lastname" required>
				</div>
				<div class= "form-group">
					<label>Approximate size in acres: </label>
					<input name="size" type="number" class="form-control" placeholder="Enter size" min="0" required>
				</div>
				<div class= "form-group">
					<label>Current status of the fire: </label>
					<select class ="form-control" name= "currentStatus" required>
						<option value="burning">Still burning</option>
						<option value="smoky">Still smoky</option>
						<option value="Nonactive" >Not active</option>
					</select>
				</div>
				<button type="submit" class="btn btn-primary">Submit</button>
			</form>
			<c:if test="${formSubmittedInsert}">
    		<p style="color: red;"><b>${errorMessageInsert}</b></p>
			</c:if>
	</div>
</body>
</html>