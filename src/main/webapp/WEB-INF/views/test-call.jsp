
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String user = (String) session.getAttribute("user");

    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Test WebSocket - 73-Mail</title>
</head>
<body>
    <h2>Test WebSocket 73-Mail</h2>

    <p>Utilisateur : <%= user %></p>
    <p id="status">Connexion en cours...</p>

    <script>
        const status = document.getElementById("status");

        const protocol = location.protocol === "https:" ? "wss:" : "ws:";
        const socketUrl =
            protocol + "//" + location.host +
            "<%= request.getContextPath() %>/call-signal";

        const socket = new WebSocket(socketUrl);

        socket.onopen = () => {
            status.textContent = "WebSocket connecté !";
            status.style.color = "green";
            console.log("WebSocket connecté");
        };

        socket.onerror = (error) => {
            status.textContent = "Erreur WebSocket";
            status.style.color = "red";
            console.error("Erreur WebSocket", error);
        };

        socket.onclose = (event) => {
            status.textContent =
                "Connexion fermée (code : " + event.code + ")";
            console.log("WebSocket fermé", event);
        };
    </script>
</body>
</html>
