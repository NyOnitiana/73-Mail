<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:set var="ctx" value="${pageContext.request.contextPath}" />

        <!DOCTYPE html>
        <html lang="fr">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link rel="stylesheet" href="${ctx}/css/base.css">
            <link rel="stylesheet" href="${ctx}/css/chat.css">
            <title>73-Mail - Discussions</title>
        </head>

        <body>

            <main class="main-box chat-box">

                <section class="chat-layout">

                    <!-- ASIDE : LISTE DES CONTACTS -->
                    <aside class="chat-sidebar" aria-label="Discussions">

                        <div class="chat-sidebar-heading">
                            <p class="chat-sidebar-title">Discussions</p>

                            <button type="button" id="add-contact-button" class="add-contact-button"
                                aria-label="Ajouter un contact" title="Ajouter un contact">
                                +
                            </button>
                        </div>
                        <div class="chat-sidebar-body">
                            <ul id="chat-contacts" class="chat-contacts">

                                <c:forEach var="contact" items="${contacts}">
                                    <li class="contact-item">
                                        <button type="button" class="contact-btn">
                                            <img src="${ctx}/imagefile/iconfile/user-round.svg" alt="">
                                            <span class="contact-name">
                                                <c:out value="${contact}" />
                                            </span>
                                        </button>
                                    </li>
                                </c:forEach>

                            </ul>

                            <p id="contacts-empty" class="chat-empty" <c:if test="${not empty contacts}">hidden</c:if>>
                                Aucun contact pour le moment.
                            </p>
                        </div>
                        <!-- PIED : fixe en bas -->
                        <div class="chat-sidebar-footer">
                            <a href="${ctx}/inbox" class="chat-return-btn">
                                <img src="${ctx}/imagefile/iconfile/arrow-left.svg" alt="">
                                <span>Retour à 73-Mail</span>
                            </a>
                        </div>
                    </aside>


                    <!-- PANNEAU DE CONVERSATION -->
                    <section class="chat-panel" aria-label="Conversation">

                        <header class="chat-header">
                            <h2 id="chat-title">Sélectionnez une discussion</h2>

                            <button type="button" id="add-to-contacts-btn" class="add-to-contacts-btn" hidden>
                                + Ajouter aux contacts
                            </button>
                        </header>
						<div id="chat-messages" class="chat-messages" aria-live="polite">
                            <p id="chat-empty" class="chat-empty">
                                Choisissez une personne à gauche.
                            </p>
                        </div>
                        <p id="chat-status" class="chat-status" role="status" aria-live="polite"></p>

                        <form id="chat-form" class="chat-form" autocomplete="off">

                            <input type="text" id="chat-input" name="text" maxlength="2000"
                                placeholder="Écrire un message..." aria-label="Message" disabled>

                            <button type="submit" id="chat-send" aria-label="Envoyer" disabled>
                                <img src="${ctx}/imagefile/iconfile/send.svg" alt="">
                            </button>

                        </form>

                    </section>

                </section>

            </main>


            <!-- FENÊTRE D'AJOUT DE CONTACT -->
            <div id="add-contact-modal" class="add-contact-modal" hidden>

                <div class="add-contact-content">

                    <h2>Ajouter un contact</h2>

                    <form id="add-contact-form">

                        <label for="contact-email">Adresse e-mail</label>

                        <input type="email" id="contact-email" name="email" placeholder="exemple@73mail.mg" required>

                        <p id="add-contact-status" role="status"></p>

                        <div class="add-contact-actions">

                            <button type="button" id="close-contact-modal">
                                Annuler
                            </button>

                            <button type="submit" id="submit-contact">
                                Ajouter
                            </button>

                        </div>

                    </form>

                </div>

            </div>


            <!-- MODÈLE D'UN MESSAGE -->
            <template id="message-template">
                <div class="message">
                    <div class="message-bubble"></div>
                    <time class="message-time"></time>
                </div>
            </template>


            <!-- CONFIGURATION TRANSMISE À JAVASCRIPT -->
            <div id="chat-config" hidden data-ctx="${ctx}"></div>

            <span id="chat-current-user" hidden>
                <c:out value="${sessionScope.chatUser}" />
            </span>

            <script>
                const chatConfig = document.getElementById("chat-config");
                const currentUserElement = document.getElementById("chat-current-user");

                window.APP = {
                    ctx: chatConfig.dataset.ctx,
                    user: currentUserElement.textContent.trim(),
                    savedContacts: [
                        <c:forEach var="contact" items="${savedContacts}" varStatus="status">
                            "${contact}"${!status.last ? ',' : ''}
                        </c:forEach>
                    ]
                };
            </script>

            <script src="${ctx}/jsfile/chat.js" defer></script>

        </body>

        </html>