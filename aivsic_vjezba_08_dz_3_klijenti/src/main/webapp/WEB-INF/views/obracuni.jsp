<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page
	import="java.util.List, edu.unizg.foi.nwtis.podaci.Obracun, edu.unizg.foi.nwtis.podaci.Partner"%>
<%@ page import="java.text.SimpleDateFormat, java.util.Date"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Pregled obračuna</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
<style>
.desno {
	text-align: right;
}

.table-container {
	overflow-x: auto;
}

.filter-form {
	display: flex;
	flex-wrap: wrap;
	gap: 16px;
	align-items: center;
}

.filter-form label {
	min-width: 90px;
}
</style>
</head>
<body>
	<h1>Pregled obračuna</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a href="${pageContext.servletContext.contextPath}/index.jsp">Početna
				stranica Partner</a></li>
	</ul>

	<div class="status-section">
		<form method="GET"
			action="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/obracuni"
			class="filter-form">
			<label for="od">Od datuma:</label> <input type="date" id="od"
				name="od" value="${param.od}" /> <label for="do">Do datuma:</label>
			<input type="date" id="do" name="do" value="${param.do}" /> <label
				for="tip">Tip obračuna:</label> <select id="tip" name="tip">
				<option value=""
					${param.tip == null || param.tip == '' ? 'selected' : ''}>Svi</option>
				<option value="jelo" ${param.tip == 'jelo' ? 'selected' : ''}>Jelo</option>
				<option value="piće" ${param.tip == 'piće' ? 'selected' : ''}>Piće</option>
			</select> <label for="partnerId">Partner:</label> <select id="partnerId"
				name="partnerId">
				<option value=""
					${param.partnerId == null || param.partnerId == '' ? 'selected' : ''}>Svi</option>
				<%
				List<Partner> partneri = (List<Partner>) request.getAttribute("partneri");
				String selectedPartner = request.getParameter("partnerId");
				if (partneri != null) {
				  for (Partner p : partneri) {
				    String selected =
				    (selectedPartner != null && selectedPartner.equals(String.valueOf(p.id()))) ? "selected"
				        : "";
				%>
				<option value="<%=p.id()%>" <%=selected%>><%=p.naziv()%>
					[ID:
					<%=p.id()%>]
				</option>
				<%
				}
				}
				%>
			</select>
			<button type="submit">Filtriraj</button>
		</form>
	</div>

	<div class="status-section">
		<div class="table-container">
			<table class="data-table">
				<tr>
					<th>Id</th>
					<th>Partner</th>
					<th>Jelo/Piće</th>
					<th>Količina</th>
					<th>Cijena</th>
					<th>Vrijeme</th>
				</tr>
				<%
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				int i = 0;
				List<Obracun> obracuni = (List<Obracun>) request.getAttribute("obracuni");
				if (obracuni != null && !obracuni.isEmpty()) {
				  for (Obracun o : obracuni) {
				    i++;
				%>
				<tr>
					<td class="desno"><%=o.id()%></td>
					<td><%=o.partner()%></td>
					<td><%=o.jelo() ? "Jelo" : "Piće"%></td>
					<td class="desno"><%=o.kolicina()%></td>
					<td class="desno"><%=o.cijena()%></td>
					<td><%=sdf.format(new Date(o.vrijeme()))%></td>
				</tr>
				<%
				}
				} else {
				%>
				<tr>
					<td colspan="7" style="text-align: center; color: #c62828;">Nema
						obračuna za prikaz.</td>
				</tr>
				<%
				}
				%>
			</table>
		</div>
	</div>
</body>
</html>
