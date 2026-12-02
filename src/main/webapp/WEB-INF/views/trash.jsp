```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>73-Mail - Corbeille</title>

    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/layout.css">
    <link rel="stylesheet" href="${ctx}/css/header.css">
    <link rel="stylesheet" href="${ctx}/css/sidebar.css">
    <link rel="stylesheet" href="${ctx}/css/inbox.css">
    <link rel="stylesheet" href="${ctx}/css/compose.css">
    <link rel="stylesheet" href="${ctx}/css/trash.css">
    <link rel="stylesheet" href="${ctx}/css/responsive.css">
</head>

<body>

<div class="app-container">

    <!-- ================= HEADER ================= -->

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

                <input type="search"
                       name="q"
                       placeholder="Rechercher des e-mails..."
                       aria-label="Rechercher des e-mails">

            </form>

        </div>

        <div class="head-right">

            <!-- PARAMÈTRES -->

            <div class="settings">

                <button class="parameter"
                        type="button"
                        id="settings-button"
                        aria-label="Paramètres"
                        aria-expanded="false"
                        aria-controls="settings-panel">

                    <img src="${ctx}/imagefile/iconfile/settings.svg" alt="">

                </button>

                <div class="settings-panel" id="settings-panel" hidden>

                    <div class="settings-header">

                        <h2>Paramètres</h2>

                        <button type="button" id="close-settings" aria-label="Fermer">
                            &times;
                        </button>

                    </div>

                    <div class="settings-options" id="settings-options">

                        <button type="button"
                                class="settings-option"
                                data-settings-view="email">

                            <img src="${ctx}/imagefile/iconfile/mail.svg" alt="">

                            <span>Modifier l'adresse e-mail</span>

                            <span class="settings-arrow">›</span>

                        </button>

                        <button type="button"
                                class="settings-option"
                                data-settings-view="password">

                            <img src="${ctx}/imagefile/iconfile/lock.svg" alt="">

                            <span>Modifier le mot de passe</span>

                            <span class="settings-arrow">›</span>

                        </button>

                    </div>

                    <!-- MODIFICATION EMAIL -->

                    <div class="settings-view" id="email-settings" hidden>

                        <button type="button"
                                class="settings-back"
                                data-settings-back>
                            ← Retour
                        </button>

                        <h3>Modifier l'adresse e-mail</h3>

                        <form id="change-email-form">

                            <div class="settings-field">

                                <label for="current-email">Adresse actuelle</label>

                                <input type="email"
                                       id="current-email"
                                       value="${sessionScope.user}@73mail.mg"
                                       readonly>

                            </div>

                            <div class="settings-field">

                                <label for="new-email">Nouvelle adresse e-mail</label>

                                <input type="email"
                                       id="new-email"
                                       name="newEmail"
                                       placeholder="Nouvelle adresse"
                                       required>

                            </div>

                            <div class="settings-field">

                                <label for="confirm-email">Confirmer la nouvelle adresse</label>

                                <input type="email"
                                       id="confirm-email"
                                       name="confirmEmail"
                                       placeholder="Confirmer l'adresse"
                                       required>

                            </div>

                            <p id="email-settings-status" role="status"></p>

                            <button type="button"
                                    id="save-email-btn"
                                    class="settings-save-btn">
                                Enregistrer
                            </button>

                        </form>

                    </div>

                    <!-- MODIFICATION MOT DE PASSE -->

                    <div class="settings-view" id="password-settings" hidden>

                        <button type="button"
                                class="settings-back"
                                data-settings-back>
                            ← Retour
                        </button>

                        <h3>Modifier le mot de passe</h3>

                        <form id="change-password-form">

                            <div class="settings-field">

                                <label for="current-password">Mot de passe actuel</label>

                                <input type="password"
                                       id="current-password"
                                       name="currentPassword"
                                       placeholder="Mot de passe actuel"
                                       autocomplete="current-password"
                                       required>

                            </div>

                            <div class="settings-field">

                                <label for="new-password">Nouveau mot de passe</label>

                                <input type="password"
                                       id="new-password"
                                       name="newPassword"
                                       placeholder="Nouveau mot de passe"
                                       autocomplete="new-password"
                                       required>

                            </div>

                            <div class="settings-field">

                                <label for="confirm-password">Confirmer le mot de passe</label>

                                <input type="password"
                                       id="confirm-password"
                                       name="confirmPassword"
                                       placeholder="Confirmer le mot de passe"
                                       autocomplete="new-password"
                                       required>

                            </div>

                            <p id="password-settings-status" role="status"></p>

                            <button type="button"
                                    id="save-password-btn"
                                    class="settings-save-btn">
                                Enregistrer
                            </button>

                        </form>

                    </div>

                </div>

            </div>

            <!-- PROFIL -->

            <div class="profil">

                <button class="butt-profil-img"
                        type="button"
                        aria-label="Menu du compte"
                        id="profil-button"
                        aria-haspopup="true"
                        aria-expanded="false"
                        aria-controls="profil-menu-drop">

                    <img src="${ctx}/imagefile/iconfile/user-round.svg" alt="">

                </button>

                <div class="menu-profil" id="profil-menu-drop" hidden>

                    <div class="profile-menu-header">

                        <button type="button"
                                class="profile-menu-close"
                                id="close-profile-menu"
                                aria-label="Fermer">
                            ×
                        </button>

                        <div class="profile-account">

                            <div class="profile-avatar">

                                <span class="profile-avatar-initial"
                                      id="profile-avatar-initial"></span>

                            </div>

                            <div class="profile-account-info">

                                <strong>
                                    <c:out value="${sessionScope.user}" />
                                </strong>

                                <span>
                                    <c:out value="${sessionScope.user}" />@73mail.mg
                                </span>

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

    <!-- ================= BODY ================= -->

    <div class="app-body">

        <!-- SIDEBAR -->

        <aside class="sidebar" id="sidebar">

            <button type="button" class="compose-btn" id="open-compose-btn">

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

                <a href="${ctx}/sent" class="nav-link active" aria-current="page">
                    <img src="${ctx}/imagefile/iconfile/send.svg" alt="">
                    <span>Envoyés</span>
                </a>
                
                <a href="${ctx}/calls" class="nav-link">
				    <img src="${ctx}/imagefile/iconfile/phone.svg" alt="">
				
				    <span>Appels</span>
			   </a>
		
				<a href="${ctx}/meetings" class="nav-link">
				
				    <img src="${ctx}/imagefile/iconfile/video.svg" alt="">
				
				    <span>Réunions</span>
				
				</a>

                <a href="${ctx}/trash"
                   class="nav-link active"
                   aria-current="page">

                    <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

                    <span>Corbeille</span>

                </a>

            </nav>

        </aside>

        <!-- CONTENU CORBEILLE -->

        <main class="main-box">

            <div class="head-box">

                <h1 id="page-title">

                    <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

                    Corbeille

                </h1>

                <span id="nb-box">
                    Messages supprimés
                </span>

            </div>

            <div class="conversation-box">

                <c:choose>

                    <c:when test="${empty mails}">

                        <div class="empty-state">

                            <h3>La corbeille est vide</h3>

                            <p>Les messages supprimés apparaîtront ici.</p>

                        </div>

                    </c:when>

                    <c:otherwise>

                        <div class="conversation-list">

                            <c:forEach var="mail" items="${mails}">

                                <c:url var="conversationUrl" value="/conversation">

                                    <c:param name="id" value="${mail.id}" />

                                    <c:param name="folder" value="Trash" />

                                </c:url>

                                <div class="conversation-item"
                                     data-id="<c:out value='${mail.id}'/>"
                                     data-href="${conversationUrl}">

                                    <div class="conversation-selection">

                                        <input type="checkbox"
                                               class="select-checkbox"
                                               aria-label="Sélectionner ce message">

                                    </div>

                                    <div class="conversation-info">

                                        <div class="conversation-sender">

                                            <c:out value="${mail.senderName}" />

                                        </div>

                                        <div class="conversation-subject">

                                            <c:out value="${mail.subject}" />

                                        </div>

                                        <div class="conversation-preview">

                                            <c:out value="${mail.preview}" />

                                        </div>

                                    </div>

                                    <div class="conversation-date">

                                        <c:out value="${mail.dateLabel}" />

                                    </div>

                                    <div class="conversation-actions">

                                        <button type="button"
                                                class="restore-btn"
                                                title="Restaurer"
                                                aria-label="Restaurer ce message">

                                            Restaurer

                                        </button>

                                        <button type="button"
                                                class="delete-btn"
                                                title="Supprimer définitivement"
                                                aria-label="Supprimer définitivement ce message">

                                            Supprimer

                                        </button>

                                    </div>

                                </div>

                            </c:forEach>

                        </div>

                    </c:otherwise>

                </c:choose>

            </div>

        </main>

    </div>

</div>

<!-- ================= FENÊTRE COMPOSITION ================= -->

<div class="compose-window" id="compose-window" hidden>

    <form id="compose-form"
          action="${ctx}/send"
          method="post"
          enctype="multipart/form-data"
          novalidate>

        <div class="compose-header">

            <h2>Nouveau message</h2>

            <button type="button"
                    id="close-compose-btn"
                    aria-label="Fermer">

                <img src="${ctx}/imagefile/iconfile/x.svg" alt="">

            </button>

        </div>

        <div class="compose-recipient">

            <div class="recipient-label" id="recipient-label">
                Destinataire
            </div>

            <div class="recipient-input" id="recipient-input" hidden>

                <label for="recipient-email">À :</label>

                <input type="email"
                       id="recipient-email"
                       name="to"
                       placeholder="Adresse e-mail">

            </div>

        </div>

        <div class="compose-subject">

            <input type="text"
                   id="compose-subject"
                   name="subject"
                   placeholder="Objet"
                   aria-label="Objet">

        </div>

        <div class="compose-body">

            <textarea id="compose-message"
                      name="body"
                      placeholder="Écrire votre message..."
                      aria-label="Message"></textarea>

        </div>

        <p id="compose-status"
           class="compose-status"
           role="status"
           aria-live="polite"></p>

        <div class="compose-footer">

            <div class="compose-footer-left">

                <button type="submit" id="send-compose-btn">
                    Envoyer
                </button>

                <button type="button"
                        id="attach-file-btn"
                        aria-label="Joindre un fichier">

                    <img src="${ctx}/imagefile/iconfile/paperclip.svg" alt="">

                </button>

                <input type="file"
                       id="compose-file"
                       name="attachment"
                       hidden>

                <span id="file-name"></span>

            </div>

            <button type="button"
                    id="delete-compose-btn"
                    aria-label="Supprimer le brouillon">

                <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

            </button>

        </div>

    </form>

</div>

<!-- ================= JAVASCRIPT ================= -->

<script>
    window.APP = { ctx: "${ctx}" };
</script>

<script src="${ctx}/jsfile/trash.js" defer></script>
<script src="${ctx}/jsfile/compose.js" defer></script>
<script src="${ctx}/jsfile/layout.js" defer></script>

</body>
</html>
```
