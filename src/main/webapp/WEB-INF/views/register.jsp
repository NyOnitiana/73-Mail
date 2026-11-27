<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>73-Mail - Inscription</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/base.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body class="auth">
  <div class="auth-card">
    <h1>Créer un compte</h1>
    <p class="auth-sub">Ton adresse sera <strong>identifiant@73mail.mg</strong></p>

    <% if (request.getAttribute("error") != null) { %>
      <p class="auth-error"><%= request.getAttribute("error") %></p>
    <% } %>

    <form method="post" action="register">
      <label for="user">Identifiant</label>
      <input id="user" name="user" required autofocus
             pattern="[a-z][a-z0-9._-]{2,30}"
             title="Minuscules, chiffres, . _ - (3 à 31 caractères)">
      <p class="auth-hint">Minuscules, chiffres, point, tiret. 3 caractères minimum.</p>

      <label for="pass">Mot de passe</label>
      <input id="pass" name="pass" type="password" required minlength="8">

      <label for="pass2">Confirmer le mot de passe</label>
      <input id="pass2" name="pass2" type="password" required minlength="8">

      <button type="submit" class="btn-primary">S'inscrire</button>
    </form>

    <p class="auth-link">Déjà un compte ? <a href="login">Se connecter</a></p>
  </div>
</body>
</html>