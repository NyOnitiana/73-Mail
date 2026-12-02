<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${ctx}/css/base.css">
	<link rel="stylesheet" href="${ctx}/css/chat.css?v=2">
    <title>73-Mail - Discussions</title>
</head>
<body>
    <main class="main-box chat-box">
        <section class="chat-layout">
			<aside class="chat-sidebar" aria-label="Discussions">
			
			    <!-- EN-TÊTE : fixe en haut -->
			    <p class="chat-sidebar-title">Discussions</p>
			
			    <!-- CORPS : seule zone qui défile -->
			    <div class="chat-sidebar-body">
			
			        <ul id="chat-contacts" class="chat-contacts">
						<c:forEach var="contact" items="${contacts}">
						
						    <%-- Choisit l'une des 6 couleurs d'après le nom (toujours la même pour un même nom) --%>
						    <c:set var="colorIndex"
       						value="${(fn:indexOf('abcdefghijklmnopqrstuvwxyz', fn:toLowerCase(fn:substring(contact, 0, 1))) + 26) % 6}" />
						
						    <li class="contact-item" data-user="<c:out value='${contact}'/>">
						        <button type="button" class="contact-btn">
						            <span class="contact-avatar avatar-${colorIndex}" aria-hidden="true">
						                <c:out value="${fn:toUpperCase(fn:substring(contact, 0, 1))}" />
						            </span>
						            <span class="contact-name"><c:out value="${contact}" /></span>
						        </button>
						    </li>
						
						</c:forEach>
			        </ul>
			
			        <c:if test="${empty contacts}">
			            <p id="contacts-empty" class="chat-empty">Aucun contact pour le moment.</p>
			        </c:if>
			
			    </div>
			
			    <!-- PIED : fixe en bas -->
			    <div class="chat-sidebar-footer">
			        <a href="${ctx}/inbox" class="chat-return-btn">
			            <img src="${ctx}/imagefile/iconfile/arrow-left.svg" alt="">
			            <span>Retour à 73-Mail</span>
			        </a>
			    </div>
			
			</aside>

            <section class="chat-panel" aria-label="Conversation">
                <header class="chat-header">
                    <h2 id="chat-title">Sélectionnez une discussion</h2>
                </header>

                <div id="chat-messages" class="chat-messages" aria-live="polite">
                    <p id="chat-empty" class="chat-empty">Choisissez une personne à gauche.</p>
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

    <template id="message-template">
        <div class="message">
            <div class="message-bubble"></div>
            <time class="message-time"></time>
        </div>
    </template>

    <%-- Les attributs HTML sont échappés avant d'être lus par JavaScript. --%>
    <div id="chat-config" hidden data-ctx="${ctx}"></div>
	    <span id="chat-current-user" hidden>
	    	<c:out value="${sessionScope.chatUser}" />
		</span>

    <script>
        const chatConfig = document.getElementById("chat-config");
        const currentUserElement = document.getElementById("chat-current-user");
        window.APP = {
            ctx: chatConfig.dataset.ctx,
            user: currentUserElement.textContent.trim()
        };
    </script>
    <script src="${ctx}/jsfile/chat.js" defer></script>
</body>
</html>