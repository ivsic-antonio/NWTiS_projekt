<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Dodavanje partnera</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
<style>
.dodaj-form {
	max-width: 400px;
	margin: 40px auto;
}

.poruka {
	font-weight: bold;
	margin-bottom: 18px;
	padding: 10px 15px;
	border-radius: 6px;
}

.poruka-success {
	background: #e8f5e9;
	color: #2e7d32;
	border: 1px solid #2e7d32;
}

.poruka-error {
	background: #ffebee;
	color: #c62828;
	border: 1px solid #c62828;
}
</style>
</head>
<body>
	<h1>Dodavanje partnera</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a href="${pageContext.servletContext.contextPath}/index.jsp">Početna
				stranica Partner</a></li>
	</ul>
	<div class="status-section dodaj-form">

		<form method="post"
			action="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/dodajPartnera"
			style="display: flex; flex-direction: column; gap: 18px;">

			<label for="naziv">Id partnera:</label> <input type="text" id="id"
				name="id" required="required" /> <label for="naziv">Naziv
				partnera:</label> <input type="text" id="naziv" name="naziv"
				required="required" /> <label for="vrstaKuhinje">Vrsta
				kuhinje:</label> <input type="text" id="vrstaKuhinje" name="vrstaKuhinje"
				required="required" /> <label for="adresa">Adresa:</label> <input
				type="text" id="adresa" name="adresa" required="required" /> <label
				for="mreznaVrata">Mrežna vrata:</label> <input type="number"
				id="mreznaVrata" name="mreznaVrata" required="required" /> <label
				for="mreznaVrataKraj">Mrežna vrata za kraj:</label> <input
				type="number" id="mreznaVrataKraj" name="mreznaVrataKraj"
				required="required" /> <label for="gpsSirina">GPS širina:</label> <input
				type="number" step="any" id="gpsSirina" name="gpsSirina"
				required="required" /> <label for="gpsDuzina">GPS dužina:</label> <input
				type="number" step="any" id="gpsDuzina" name="gpsDuzina"
				required="required" /> <label for="sigurnosniKod">Sigurnosni
				kod:</label> <input type="text" id="sigurnosniKod" name="sigurnosniKod"
				required="required" /> <label for="adminKod">Admin kod:</label> <input
				type="text" id="adminKod" name="adminKod" required="required" />

			<button type="submit">Dodaj partnera</button>
		</form>

	</div>
</body>
</html>
