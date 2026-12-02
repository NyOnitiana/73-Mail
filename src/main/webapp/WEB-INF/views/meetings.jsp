```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Réunions - 73-Mail</title>

    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/layout.css">
    <link rel="stylesheet" href="${ctx}/css/header.css">
    <link rel="stylesheet" href="${ctx}/css/sidebar.css">
    <link rel="stylesheet" href="${ctx}/css/meetings.css">
    <link rel="stylesheet" href="${ctx}/css/responsive.css">
</head>

<body>
<div class="app-container">

    <!-- HEADER -->
    <header class="header">
        <div class="head-left">
            <button class="burger-menu" type="button"
                    aria-label="Afficher ou masquer le menu latéral"
                    id="sidebar-toggle">
                <img src="${ctx}/imagefile/iconfile/menu.svg" alt="">
            </button>

            <img src="${ctx}/imagefile/iconfile/logo.svg" alt="Logo 73-Mail">
            <span class="site-name">73-Mail</span>
        </div>

        <div class="head-center">
            <form action="${ctx}/inbox" method="get" role="search">
                <input type="search" name="q"
                       placeholder="Rechercher des e-mails..."
                       aria-label="Rechercher des e-mails">
            </form>
        </div>

        <div class="head-right">

            <!-- PARAMÈTRES -->
            <div class="settings">
                <button class="parameter" type="button"
                        id="settings-button"
                        aria-label="Paramètres"
                        aria-expanded="false"
                        aria-controls="settings-panel">
                    <img src="${ctx}/imagefile/iconfile/settings.svg" alt="">
                </button>

                <div class="settings-panel" id="settings-panel" hidden>
                    <div class="settings-header">
                        <h2>Paramètres</h2>
                        <button type="button" id="close-settings"
                                aria-label="Fermer">&times;</button>
                    </div>

                    <div class="settings-options" id="settings-options">
                        <button type="button" class="settings-option"
                                data-settings-view="email">
                            <img src="${ctx}/imagefile/iconfile/mail.svg" alt="">
                            <span>Modifier l'adresse e-mail</span>
                            <span class="settings-arrow">›</span>
                        </button>

                        <button type="button" class="settings-option"
                                data-settings-view="password">
                            <img src="${ctx}/imagefile/iconfile/lock.svg" alt="">
                            <span>Modifier le mot de passe</span>
                            <span class="settings-arrow">›</span>
                        </button>
                    </div>

                    <div class="settings-view" id="email-settings" hidden>
                        <button type="button" class="settings-back"
                                data-settings-back>← Retour</button>
                        <h3>Modifier l'adresse e-mail</h3>

                        <form id="change-email-form">
                            <div class="settings-field">
                                <label for="current-email">Adresse actuelle</label>
                                <input type="email" id="current-email"
                                       value="${sessionScope.user}@73mail.mg"
                                       readonly>
                            </div>

                            <div class="settings-field">
                                <label for="new-email">Nouvelle adresse e-mail</label>
                                <input type="email" id="new-email" name="newEmail"
                                       placeholder="Nouvelle adresse" required>
                            </div>

                            <div class="settings-field">
                                <label for="confirm-email">Confirmer la nouvelle adresse</label>
                                <input type="email" id="confirm-email"
                                       name="confirmEmail"
                                       placeholder="Confirmer l'adresse" required>
                            </div>

                            <p id="email-settings-status" role="status"></p>
                            <button type="button" id="save-email-btn"
                                    class="settings-save-btn">Enregistrer</button>
                        </form>
                    </div>

                    <div class="settings-view" id="password-settings" hidden>
                        <button type="button" class="settings-back"
                                data-settings-back>← Retour</button>
                        <h3>Modifier le mot de passe</h3>

                        <form id="change-password-form">
                            <div class="settings-field">
                                <label for="current-password">Mot de passe actuel</label>
                                <input type="password" id="current-password"
                                       name="currentPassword"
                                       placeholder="Mot de passe actuel"
                                       autocomplete="current-password" required>
                            </div>

                            <div class="settings-field">
                                <label for="new-password">Nouveau mot de passe</label>
                                <input type="password" id="new-password"
                                       name="newPassword"
                                       placeholder="Nouveau mot de passe"
                                       autocomplete="new-password" required>
                            </div>

                            <div class="settings-field">
                                <label for="confirm-password">Confirmer le mot de passe</label>
                                <input type="password" id="confirm-password"
                                       name="confirmPassword"
                                       placeholder="Confirmer le mot de passe"
                                       autocomplete="new-password" required>
                            </div>

                            <p id="password-settings-status" role="status"></p>
                            <button type="button" id="save-password-btn"
                                    class="settings-save-btn">Enregistrer</button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- PROFIL -->
            <div class="profil">
                <button class="butt-profil-img" type="button"
                        aria-label="Menu du compte"
                        id="profil-button"
                        aria-haspopup="true"
                        aria-expanded="false"
                        aria-controls="profil-menu-drop">
                    <img src="${ctx}/imagefile/iconfile/user-round.svg" alt="">
                </button>

                <div class="menu-profil" id="profil-menu-drop" hidden>
                    <div class="profile-menu-header">
                        <button type="button" class="profile-menu-close"
                                id="close-profile-menu"
                                aria-label="Fermer">×</button>

                        <div class="profile-account">
                            <div class="profile-avatar">
                                <span class="profile-avatar-initial"
                                      id="profile-avatar-initial"></span>
                            </div>

                            <div class="profile-account-info">
                                <strong><c:out value="${sessionScope.user}" /></strong>
                                <span><c:out value="${sessionScope.user}" />@73mail.mg</span>
                            </div>
                        </div>
                    </div>

                    <div class="profile-menu-actions">
                        <a href="${ctx}/logout" class="profile-menu-item">
                            <img src="${ctx}/imagefile/iconfile/log-out.svg" alt="">
                            <span>Déconnexion</span>
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </header>

    <!-- CORPS -->
    <div class="app-body">

        <!-- SIDEBAR -->
        <aside class="sidebar" id="sidebar">

            <button type="button" class="compose-btn"
                    onclick="window.location.href='${ctx}/inbox'">
                <img src="${ctx}/imagefile/iconfile/square-pen.svg" alt="">
                <span>Rédiger</span>
            </button>

            <nav class="sidebar-nav" aria-label="Dossiers">
                <a href="${ctx}/inbox" class="nav-link">
                    <img src="${ctx}/imagefile/iconfile/inbox.svg" alt="">
                    <span>Boîte de réception</span>
                </a>

                <a href="${ctx}/sent" class="nav-link">
                    <img src="${ctx}/imagefile/iconfile/send.svg" alt="">
                    <span>Envoyés</span>
                </a>

                <a href="${ctx}/chat" class="nav-link">
                    <img src="${ctx}/imagefile/iconfile/messages-circle.svg" alt="">
                    <span>Chat</span>
                </a>

                <a href="${ctx}/calls" class="nav-link">
                    <img src="${ctx}/imagefile/iconfile/phone.svg" alt="">
                    <span>Appels</span>
                </a>

                <a href="${ctx}/meetings" class="nav-link active"
                   aria-current="page">
                    <img src="${ctx}/imagefile/iconfile/video.svg" alt="">
                    <span>Réunions</span>
                </a>

                <a href="${ctx}/trash" class="nav-link">
                    <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">
                    <span>Corbeille</span>
                </a>
            </nav>
        </aside>

        <!-- CONTENU RÉUNIONS -->
        <main class="main-box">
            <div class="meetings-page">

                <div class="head-box">
                    <h1>Réunions</h1>
                </div>

                <p>Organisez des réunions vidéo avec plusieurs participants.</p>

                <section class="meeting-panel">
                    <h2>Nouvelle réunion</h2>
                    <button type="button" id="create-meeting">
                        Créer une réunion
                    </button>
                    <p id="meeting-link"></p>
                </section>

                <section class="meeting-panel">
                    <h2>Rejoindre une réunion</h2>
                    <input type="text" id="meeting-code"
                           placeholder="Code ou lien de réunion">
                    <button type="button" id="join-meeting">
                        Rejoindre
                    </button>
                </section>

            </div>
        </main>
    </div>
</div>

<script>
    window.APP = {
        ctx: "${ctx}"
    };
</script>

<script src="${ctx}/jsfile/layout.js" defer></script>

</body>
</html>
```
