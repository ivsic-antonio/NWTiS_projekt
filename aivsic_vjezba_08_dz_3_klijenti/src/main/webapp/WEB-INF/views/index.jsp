<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Početna stranica Partner</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
</head>
<body>
	<h1>Početna stranica Partner</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a
			href="${pageContext.servletContext.contextPath}/index.xhtml">Početna
				stranica Partner</a></li>
	</ul>
	<div class="main-layout">
		<div class="quick-links-section">
			<h2>Brzi linkovi</h2>
			<ul class="quick-links-list">
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/provjera"
					class="main-link">Provjera statusa poslužitelja</a></li>
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/partneri"
					class="main-link">Popis partnera</a></li>
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/obracuni"
					class="main-link">Pregled obračuna</a></li>
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/dodajPartneraForm"
					class="main-link">Dodaj partnera (admin)</a></li>
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/spavaForm"
					class="main-link">Spavanje partnera (admin)</a></li>
				<li><a
					href="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/nadzornaKonzolaTvrtka"
					class="main-link">Nadzorna konzola tvrtka (admin)</a></li>
			</ul>
		</div>
		<div class="welcome-section">
			<h2>Dobrodošli!</h2>
			<p class="welcome-message">
				Ovo je početna stranica za Partner modul.<br> Koristite brze
				linkove lijevo za pristup funkcionalnostima tvrtke i partnera.
			</p>
		</div>
	</div>
</body>
</html>
