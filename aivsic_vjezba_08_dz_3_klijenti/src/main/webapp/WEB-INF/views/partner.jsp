<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="edu.unizg.foi.nwtis.podaci.Partner" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Detalji partnera</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.servletContext.contextPath}/resources/css/app.css">
</head>
<body>
    <h1>Detalji partnera</h1>
    <ul class="menu">
        <li><a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna stranica Tvrtka</a></li>
        <li><a href="${pageContext.servletContext.contextPath}/index.jsp">Početna stranica Partner</a></li>
    </ul>
    <div class="status-section" style="max-width:600px; margin: 30px auto;">
        <table class="data-table">
            <tr><th>ID</th><td><%= ((Partner)request.getAttribute("partner")).id() %></td></tr>
            <tr><th>Naziv</th><td><%= ((Partner)request.getAttribute("partner")).naziv() %></td></tr>
            <tr><th>Adresa</th><td><%= ((Partner)request.getAttribute("partner")).adresa() %></td></tr>
            <tr><th>Mrežna vrata</th><td><%= ((Partner)request.getAttribute("partner")).mreznaVrata() %></td></tr>
            <tr><th>Mrežna vrata za kraj</th><td><%= ((Partner)request.getAttribute("partner")).mreznaVrataKraj() %></td></tr>
            <tr><th>GPS Širina</th><td><%= ((Partner)request.getAttribute("partner")).gpsSirina() %></td></tr>
			<tr><th>GPS Dužina</th><td><%= ((Partner)request.getAttribute("partner")).gpsDuzina() %></td></tr>
			<tr><th>Sigurnosni kod</th><td><%= ((Partner)request.getAttribute("partner")).sigurnosniKod() %></td></tr>
			<tr><th>Admin kod</th><td><%= ((Partner)request.getAttribute("partner")).adminKod() %></td></tr>
        </table>
    </div>
</body>
</html>
