<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Vježba 08 - Zadaća 3 - Nadzorna konzola tvrtka</title>
<link rel="stylesheet" type="text/css"
	href="${pageContext.servletContext.contextPath}/resources/css/app.css">
</head>
<body>
	<h1>Vježba 08 - Zadaća 3 - Nadzorna konzola tvrtka</h1>
	<ul class="menu">
		<li><a
			href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna
				stranica Tvrtka</a></li>
		<li><a
			href="${pageContext.servletContext.contextPath}/index.xhtml">Početna
				stranica Partner</a></li>
	</ul>

	<div class="status-section">
    <h2 class="section-title">Status dijelova poslužitelja</h2>
    <div class="status-rows">
        <div class="status-row">
            <span class="status-label">Glavni poslužitelj:</span>
            <span class="status-value ${statusT == 'RADI' ? 'status-green' : 'status-red'}">${statusT}</span>
        </div>
        <div class="status-row">
            <span class="status-label">Registracija:</span>
            <span class="status-value ${statusT1 == 'RADI' ? 'status-green' : 'status-red'}">${statusT1}</span>
        </div>
        <div class="status-row">
            <span class="status-label">Partneri:</span>
            <span class="status-value ${statusT2 == 'RADI' ? 'status-green' : 'status-red'}">${statusT2}</span>
        </div>
    </div>
</div>

<div class="controls-section">
    <h2 class="section-title">Upravljanje poslužiteljem</h2>
    <div class="button-row">
        <button onclick="serverAction('pauza', 1)">Pauza registracije</button>
        <button onclick="serverAction('pauza', 2)">Pauza partnera</button>
    </div>
    <div class="button-row">
        <button onclick="serverAction('start', 1)">Start registracije</button>
        <button onclick="serverAction('start', 2)">Start partnera</button>
    </div>
    <div class="button-row">
        <button class="danger" onclick="serverAction('kraj', null)">Kraj rada poslužitelja</button>
    </div>
</div>

<div class="status-section">
    <h2 class="section-title">Status poslužitelja (WebSocket)</h2>
    <div class="status-rows">
        <div class="status-row">
            <span class="status-label">Status:</span>
            <span id="status" class="status-value"></span>
        </div>
        <div class="status-row">
            <span class="status-label">Broj obračuna:</span>
            <span id="brojObracuna" class="status-value"></span>
        </div>
        <div class="status-row">
            <span class="status-label">Interna poruka:</span>
            <span id="internaPoruka" class="status-value"></span>
        </div>
    </div>
    <form class="ws-form-row" onsubmit="posaljiInternuPoruku(); return false;">
        <label for="inputPoruka" class="status-label">Nova interna poruka:</label>
        <input type="text" id="inputPoruka" placeholder="Unesite internu poruku" style="padding: 6px; border-radius: 4px; border: 1px solid #ccc;">
        <button type="submit">Pošalji internu poruku</button>
    </form>
</div>

	<script type="text/javascript">
		var wsocket;
		function connect() {
			var adresa = window.location.pathname;
			var dijelovi = adresa.split("/");
			adresa = "ws://" + window.location.hostname + ":"
					+ window.location.port + "/" + dijelovi[1] + "/ws/tvrtka";
			if ('WebSocket' in window) {
				wsocket = new WebSocket(adresa);
			} else if ('MozWebSocket' in window) {
				wsocket = new MozWebSocket(adresa);
			} else {
				alert('WebSocket nije podržan od web preglednika.');
				return;
			}
			wsocket.onmessage = onMessage;
		}

		function onMessage(evt) {
			var poruka = evt.data;
			var dijelovi = poruka.split(";");
			document.getElementById("status").innerHTML = dijelovi[0];
			document.getElementById("brojObracuna").innerHTML = dijelovi[1];
			document.getElementById("internaPoruka").innerHTML = dijelovi[2] ? dijelovi[2]
					: "";
			document.getElementById("status").className = "status-value "
					+ (dijelovi[0] === "RADI" ? "status-green" : "status-red");
		}

		function posaljiInternuPoruku() {
			var input = document.getElementById("inputPoruka");
			var tekst = input.value;
			if (wsocket && wsocket.readyState === WebSocket.OPEN) {
				wsocket.send("INTERNAPORUKA;" + tekst);
				input.value = "";
			}
		}

		window.addEventListener("load", connect, false);

		function serverAction(action, id) {
			var path = "${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/"
					+ action;
			if (id !== null) {
				path += "/" + id;
			}
			window.location.href = path;
		}
	</script>
</body>
</html>
