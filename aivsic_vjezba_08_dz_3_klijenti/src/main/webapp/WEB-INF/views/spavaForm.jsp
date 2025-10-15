<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Aktivacija spavanja</title>
    <link rel="stylesheet" type="text/css"
          href="${pageContext.servletContext.contextPath}/resources/css/app.css">
    <style>
        .spava-form { max-width: 400px; margin: 40px auto; }
    </style>
</head>
<body>
    <h1 style="text-align:center;">Aktivacija spavanja poslužitelja</h1>
    <div class="status-section spava-form">
        <form method="get" action="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/spavaOdgovor"
              style="display:flex;flex-direction:column;gap:22px;">
            <label for="vrijeme" style="font-size:1.1em;">Vrijeme spavanja (sekunde):</label>
            <input type="number" id="vrijeme" name="vrijeme" min="1" required="required"
                   style="padding:10px;font-size:1.2em;width:100%;" />
            <button type="submit" style="font-size:1.1em;padding:12px 0;">Aktiviraj spavanje</button>
        </form>
    </div>
</body>
</html>
