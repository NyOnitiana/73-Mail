<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>73-Mail - Connexion</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/base.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body class="auth">
  <div class="auth-card">
    <h1>73-Mail</h1>
    <p class="auth-sub">Connecte-toi à ta boîte mail</p>

    <% if (request.getAttribute("error") != null) { %>
      <p class="auth-error"><%= request.getAttribute("error") %></p>
    <% } %>
    <% if (request.getAttribute("message") != null) { %>
      <p class="auth-ok"><%= request.getAttribute("message") %></p>
    <% } %>

    <form method="post" action="login">
      <label for="user">Identifiant</label>
      <input id="user" name="user" required autofocus>

      <label for="pass">Mot de passe</label>
      <input id="pass" name="pass" type="password" required>

      <button type="submit" class="btn-primary">Se connecter</button>
    </form>

    <p class="auth-link">Pas de compte ? <a href="register">S'inscrire</a></p>
  </div>
</body>
</html>