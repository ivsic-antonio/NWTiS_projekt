<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Provjera statusa poslužitelja</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
</head>
<body>
	<h1>Provjera statusa poslužitelja</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a
			href="${pageContext.servletContext.contextPath}/index.xhtml">Početna
				stranica Partner</a></li>
	</ul>
	<div class="status-section"
		style="max-width: 400px; margin: 40px auto;">
		<h2 style="text-align: center;">Status poslužitelja</h2>
		<p style="font-size: 1.2em; text-align: center;">
			<span class="status-label">Status:</span> <span
				class="<%="RADI".equals(request.getAttribute("status")) ? "status-green status-value"
    : "status-red status-value"%>">
				<%=request.getAttribute("status")%>
			</span>
		</p>
	</div>
</body>
</html>
