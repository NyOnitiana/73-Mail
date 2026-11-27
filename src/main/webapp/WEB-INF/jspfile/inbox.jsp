<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <link rel="stylesheet" href="${ctx}/cssfile/base.css">
    <link rel="stylesheet" href="${ctx}/cssfile/layout.css">
    <link rel="stylesheet" href="${ctx}/cssfile/header.css">
    <link rel="stylesheet" href="${ctx}/cssfile/sidebar.css">
    <link rel="stylesheet" href="${ctx}/cssfile/inbox.css">
    <link rel="stylesheet" href="${ctx}/cssfile/compose.css">

    <title>73-Mail - Boîte de réception</title>
</head>

<body>

    <div class="app-container">

        <!-- ======= EN-TÊTE ======= -->	
        <header class="header">

            <div class="head-left">

                <button class="burger-menu" type="button"
                        aria-label="Afficher ou masquer le menu latéral" id="sidebar-toggle">
                    <img src="${ctx}/imagefile/iconfile/menu.svg" alt="">
                </button>

                <img src="${ctx}/imagefile/logo.svg" alt="Logo 73-Mail">

                <span class="site-name">73-Mail</span>

            </div>

            <div class="head-center">

                <form action="${ctx}/inbox" method="get" role="search">
                    <input type="search"
                           name="q"
                           placeholder="Rechercher des e-mails..."
                           aria-label="Rechercher des e-mails"
                           value="<c:out value='${param.q}'/>">
                </form>

            </div>

            <div class="head-right">

                <button class="parameter" type="button" aria-label="Paramètres">
                    <img src="${ctx}/imagefile/iconfile/settings.svg" alt="">
                </button>

                <div class="profil">

                    <button class="butt-profil-img" type="button"
                            aria-label="Menu du profil" id="profil-button"
                            aria-haspopup="true" aria-expanded="false">
                        <img src="${ctx}/imagefile/iconfile/user-round.svg" alt="">
                    </button>

                    <div class="menu-profil" id="profil-menu-drop">

                        <a href="${ctx}/profile">
                            <img src="${ctx}/imagefile/iconfile/user-pen.svg" alt="">
                            Profil
                        </a>

                        <a href="${ctx}/logout">
                            <img src="${ctx}/imagefile/iconfile/log-out.svg" alt="">
                            Déconnexion
                        </a>

                    </div>

                </div>

            </div>

        </header>

        <div class="app-body">

            <!-- ================= BARRE LATÉRALE ================= -->

            <aside class="sidebar" id="sidebar">

                <button type="button" class="compose-btn" id="open-compose-btn">
                    <img src="${ctx}/imagefile/iconfile/square-pen.svg" alt="">
                    <span>Rédiger</span>
                </button>

                <nav class="sidebar-nav" aria-label="Dossiers">

                    <a href="${ctx}/inbox" class="nav-link active" aria-current="page">
                        <img src="${ctx}/imagefile/iconfile/inbox.svg" alt="">
                        <span>Boîte de réception</span>
                    </a>

                    <a href="${ctx}/sent" class="nav-link">
                        <img src="${ctx}/imagefile/iconfile/send.svg" alt="">
                        <span>Envoyés</span>
                    </a>

                    <a href="${ctx}/starred" class="nav-link">
                        <img src="${ctx}/imagefile/iconfile/star.svg" alt="">
                        <span>Favoris</span>
                    </a>

                    <a href="${ctx}/trash" class="nav-link">
                        <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">
                        <span>Corbeille</span>
                    </a>

                </nav>

            </aside>

            <!-- ======= CONTENU PRINCIPAL ======= -->

            <main class="main-box">

                <div class="head-box">

                    <h1 id="page-title">
                        <img src="${ctx}/imagefile/iconfile/inbox.svg" alt="">
                        Boîte de réception
                    </h1>

                    <span id="nb-box">
                        <c:out value="${conversationCount}" />
                        conversation${conversationCount > 1 ? 's' : ''}
                    </span>

                </div>

                <!-- ======= BARRE DE SÉLECTION ======= -->

                <div class="selection-toolbar" id="selection-toolbar">

                    <span id="selection-count" aria-live="polite">0 sélectionnée</span>

                    <button type="button" id="bulk-read-btn"
                            aria-label="Marquer la sélection comme lue">
                        <img src="${ctx}/imagefile/iconfile/mail-open.svg" alt="">
                    </button>

                    <button type="button" id="bulk-delete-btn"
                            aria-label="Supprimer les conversations sélectionnées">
                        <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">
                    </button>

                </div>

                <!-- ======= LISTE DES CONVERSATIONS ======= -->

                <div class="conversation-box">

                    <c:choose>

                        <c:when test="${not empty conversations}">

                            <c:forEach var="conversation" items="${conversations}">

                                <c:url var="conversationUrl" value="/conversation">
                                    <c:param name="id" value="${conversation.id}" />
                                </c:url>

                                <div class="conversation-item ${conversation.read ? 'read' : 'unread'}"
                                     data-id="<c:out value='${conversation.id}'/>"
                                     data-href="${conversationUrl}">

                                    <div class="conversation-selection">

                                        <input type="checkbox"
                                               class="select-checkbox"
                                               aria-label="Sélectionner cette conversation">

                                        <button type="button"
                                                class="star-btn ${conversation.starred ? 'active' : ''}"
                                                aria-label="${conversation.starred ? 'Retirer des favoris' : 'Ajouter aux favoris'}"
                                                aria-pressed="${conversation.starred}">

                                            <c:choose>
                                                <c:when test="${conversation.starred}">
                                                    <img src="${ctx}/imagefile/iconfile/star-filled.svg" alt="">
                                                </c:when>

                                                <c:otherwise>
                                                    <img src="${ctx}/imagefile/iconfile/star.svg" alt="">
                                                </c:otherwise>
                                            </c:choose>

                                        </button>

                                    </div>

                                    <div class="conversation-content">

                                        <span class="sender">
                                            <c:out value="${conversation.senderName}" />
                                        </span>

                                        <span class="subject">
                                            <c:out value="${conversation.subject}" />
                                        </span>

                                        <span class="excerpt">
                                            <c:out value="${conversation.preview}" />
                                        </span>

                                    </div>

                                    <div class="conversation-date">
                                        <c:out value="${conversation.dateLabel}" />
                                    </div>

                                    <div class="conversation-actions">

                                        <button type="button" class="reply-btn" aria-label="Répondre">
                                            <img src="${ctx}/imagefile/iconfile/reply.svg" alt="">
                                        </button>

                                        <button type="button" class="delete-btn" aria-label="Supprimer">
                                            <img src="${ctx}/imagefile/iconfile/trash.svg" alt="">
                                        </button>

                                        <button type="button"
                                                class="toggle-read-btn"
                                                aria-label="${conversation.read ? 'Marquer comme non lue' : 'Marquer comme lue'}">

                                            <c:choose>
                                                <c:when test="${conversation.read}">
                                                    <img src="${ctx}/imagefile/iconfile/mail-dot.svg" alt="">
                                                </c:when>

                                                <c:otherwise>
                                                    <img src="${ctx}/imagefile/iconfile/mail-open.svg" alt="">
                                                </c:otherwise>
                                            </c:choose>

                                        </button>

                                    </div>

                                </div>

                            </c:forEach>

                        </c:when>

                        <c:otherwise>

                            <p class="empty-inbox">
                                Aucune conversation pour le moment.
                            </p>

                        </c:otherwise>

                    </c:choose>

                </div>

            </main>

        </div>

    </div>

    <!-- ================= FENÊTRE DE COMPOSITION ================= -->

    <div class="compose-window" id="compose-window" hidden>

        <form id="compose-form"
              action="${ctx}/send"
              method="post"
              enctype="multipart/form-data"
              novalidate>

            <div class="compose-header">

                <h2>Nouveau message</h2>

                <button type="button" id="close-compose-btn" aria-label="Fermer">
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

            <p id="compose-status" class="compose-status" role="status" aria-live="polite"></p>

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

                    <input type="file" id="compose-file" name="attachment" hidden>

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

    <script>
        window.APP = { ctx: "${ctx}" };
    </script>
    <script src="${ctx}/jsfile/inbox.js" defer></script>
    <script src="${ctx}/jsfile/compose.js" defer></script>

</body>
</html>
