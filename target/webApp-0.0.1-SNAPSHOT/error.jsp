<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Error Page</title>
</head>
<body>

	<div>
				<h3 style="text-align: center;">Uh Oh Something went wrong... </h3>
				
				<p style="color: red;">><b>${errorMessage}</b></p>
				<p style="color: red;">><b>${errorLocation}</b></p>
				
	</div>
</body>
</html>