<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, edu.unizg.foi.nwtis.podaci.Partner"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>REST MVC - Pregled partnera</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
<style>
.desno {
	text-align: right;
}

.table-container {
	overflow-x: auto;
}
</style>
</head>
<body>
	<h1>REST MVC - Pregled partnera</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a
			href="${pageContext.servletContext.contextPath}/index.xhtml">Početna
				stranica Partner</a></li>
	</ul>
	<div class="status-section">
		<div class="table-container">
			<table class="data-table">
				<tr>
					<th>Id</th>
					<th>Naziv</th>
					<th>Adresa</th>
					<th>Mrezna vrata</th>
					<th>Mrežna vrata za kraj</th>
					<th>GPS Širina</th>
					<th>GPS Dužina</th>
					<th>Sigurnosni kod</th>
					<th>Admin kod</th>
				</tr>
				<%
				int i = 0;
				List<Partner> partneri = (List<Partner>) request.getAttribute("partneri");
				if (partneri != null && !partneri.isEmpty()) {
				  for (Partner p : partneri) {
				    i++;
				    String partnerLink = request.getContextPath() + "/mvc/tvrtka/partner/" + p.id();
				%>
				<tr>
					<td><a href="<%=partnerLink%>" class="main-link"
						style="padding: 5px 10px; font-size: 1em;"><%=p.id()%></a></td>
					<td><%=p.naziv()%></td>
					<td><%=p.adresa()%></td>
					<td><%=p.mreznaVrata()%></td>
					<td><%=p.mreznaVrataKraj()%></td>
					<td><%=p.gpsSirina()%></td>
					<td><%=p.gpsDuzina()%></td>
					<td><%=p.sigurnosniKod()%></td>
					<td><%=p.adminKod()%></td>

				</tr>
				<%
				}
				} else {
				%>
				<tr>
					<td colspan="7" style="text-align: center; color: #c62828;">Nema
						partnera za prikaz.</td>
				</tr>
				<%
				}
				%>
			</table>
		</div>
	</div>
</body>
</html>
