<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Rezultat dodavanja partnera</title>
    <link rel="stylesheet" type="text/css"
          href="${pageContext.servletContext.contextPath}/resources/css/app.css">
    <style>
        .status-section {
            max-width: 500px;
            margin: 40px auto;
            padding: 32px 24px;
            background: #fff;
            border-radius: 10px;
            box-shadow: 0 2px 12px #0001;
            text-align: center;
        }
        .poruka-success {
            color: #2e7d32;
            background: #e8f5e9;
            border: 1px solid #2e7d32;
            padding: 14px 10px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-weight: bold;
            font-size: 1.1em;
        }
        .poruka-error {
            color: #c62828;
            background: #ffebee;
            border: 1px solid #c62828;
            padding: 14px 10px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-weight: bold;
            font-size: 1.1em;
        }
        .main-link {
            display: inline-block;
            margin-top: 18px;
            padding: 10px 22px;
            background: #1565c0;
            color: #fff;
            border-radius: 6px;
            text-decoration: none;
            font-size: 1.08em;
            transition: background 0.2s;
        }
        .main-link:hover {
            background: #1976d2;
        }
    </style>
</head>
<body>
    <h1 style="text-align:center;">Rezultat dodavanja partnera</h1>
    <div class="status-section">
        <%
            String poruka = (String) request.getAttribute("poruka");
            boolean uspjeh = poruka != null && poruka.contains("uspješno");
        %>
        <% if (poruka != null) { %>
            <div class="<%= uspjeh ? "poruka-success" : "poruka-error" %>">
                <%= poruka %>
            </div>
        <% } %>
        <a class="main-link" href="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/dodajPartneraForm">
            Dodaj još jednog partnera
        </a>
    </div>
</body>
</html>
