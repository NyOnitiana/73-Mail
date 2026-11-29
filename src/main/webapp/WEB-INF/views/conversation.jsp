<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
	<%@ taglib prefix="c" uri="jakarta.tags.core" %>

		<c:set var="ctx" value="${pageContext.request.contextPath}" />

		<!DOCTYPE html>
		<html lang="fr">

		<head>
			<meta charset="UTF-8">
			<meta name="viewport" content="width=device-width, initial-scale=1.0">

			<title>Conversation - 73-Mail</title>

			<link rel="stylesheet" href="${ctx}/css/base.css">
			<link rel="stylesheet" href="${ctx}/css/layout.css">
			<link rel="stylesheet" href="${ctx}/css/header.css">
			<link rel="stylesheet" href="${ctx}/css/sidebar.css">
			<link rel="stylesheet" href="${ctx}/css/conversation.css">
			<link rel="stylesheet" href="${ctx}/css/compose.css">
			<link rel="stylesheet" href="${ctx}/css/responsive.css">
		</head>

		<body>

			<div class="app-container">

				<!-- ================= HEADER ================= -->

				<header class="header">

					<div class="head-left">

						<button class="burger-menu" type="button" aria-label="Afficher ou masquer le menu latéral"
							id="sidebar-toggle">

							<img src="${ctx}/imagefile/iconfile/menu.svg" alt="">

						</button>

						<img src="${ctx}/imagefile/logo.svg" alt="Logo 73-Mail">

						<span class="site-name">73-Mail</span>

					</div>


					<div class="head-center">

						<form action="${ctx}/inbox" method="get" role="search">

							<input type="search" name="q" placeholder="Rechercher des e-mails..."
								aria-label="Rechercher des e-mails">

						</form>

					</div>


					<div class="head-right">

						<button class="parameter" type="button" aria-label="Paramètres">

							<img src="${ctx}/imagefile/iconfile/settings.svg" alt="">

						</button>


						<div class="profil">

							<button class="butt-profil-img" type="button" aria-label="Menu du profil" id="profil-button"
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


				<!-- ================= APP BODY ================= -->

				<div class="app-body">

					<!-- ================= SIDEBAR ================= -->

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

					<!-- ================= MAIN CONTENT ================= -->

					<div class="main-box" data-conversation-id="${conversation.id}"
                        data-current-user="<c:out value='${sessionScope.user}'/>">
						<!-- ===== TOOLBAR ===== -->

						<div class="conversation-toolbar">

							<!-- Retour à la boîte de réception -->
							<button type="button" class="back-btn" id="conversation-back-btn"
								aria-label="Retour à la boîte de réception">

								<img src="${ctx}/imagefile/iconfile/arrow-left.svg" alt="">

							</button>


							<div class="toolbar-actions">

								<!-- Marquer comme non lu -->
								<button type="button" id="conversation-read-btn" aria-label="Marquer comme non lu">

									<img src="${ctx}/imagefile/iconfile/mail-dot.svg" alt="">

								</button>


								<!-- Supprimer -->
								<button type="button" id="conversation-delete-btn"
									aria-label="Supprimer la conversation">

									<img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

								</button>

							</div>

						</div>


						<!-- ===== TITRE DE LA CONVERSATION ===== -->

						<div class="conversation-heading">

							<h1>
								<c:out value="${conversation.subject}" />
							</h1>

							<span>
								<c:out value="${messageCount}" /> messages dans cette conversation
							</span>

						</div>

						<!-- ===== LISTE DES MESSAGES ===== -->

						<div class="messages-container">

							<c:forEach var="message" items="${messages}" varStatus="status">

								<article class="message-item ${status.last ? 'message-expanded' : 'message-collapsed'}"
									data-message-id="${message.id}" aria-expanded="${status.last}">

									<!-- ===== MESSAGE HEADER ===== -->

									<div class="message-header">

										<div class="sender-info">

											<div class="sender-avatar">
												<c:out value="${message.senderInitial}" />
											</div>

											<div class="sender-details">

												<strong>
													<c:out value="${message.senderName}" />
												</strong>

												<span>
													<c:out value="${message.senderEmail}" />
												</span>

											</div>

										</div>


										<div class="message-meta">

											<time datetime="${message.dateISO}">
												<c:out value="${message.dateLabel}" />
											</time>


											<div class="message-actions">

												<!-- Ajouter aux favoris -->

												<button type="button" class="message-star-btn"
													aria-label="Ajouter aux favoris" aria-pressed="false">

													<img src="${ctx}/imagefile/iconfile/star.svg" alt="">

												</button>


												<!-- Supprimer le message -->

												<button type="button" class="message-delete-btn"
													aria-label="Supprimer ce message">

													<img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

												</button>

											</div>

										</div>

									</div>


									<!-- ===== APERÇU DU MESSAGE ===== -->

									<div class="message-preview">

										<c:out value="${message.preview}" />

									</div>


									<!-- ===== CONTENU COMPLET ===== -->

									<div class="message-content">

										<p>
											<c:out value="${message.content}" />
										</p>

									</div>

								</article>

							</c:forEach>


							<!-- ===== AUCUN MESSAGE ===== -->

							<c:if test="${empty messages}">

								<div class="empty-state">

									<p>Aucun message dans cette conversation.</p>

								</div>

							</c:if>

						</div>

						<!-- ================= REPLY SECTION ================= -->

						<div class="reply-section" id="reply-section">

							<!-- ===== BOUTON RÉPONDRE ===== -->

							<button type="button" id="show-reply-btn" class="show-reply-btn" aria-expanded="false">

								<img src="${ctx}/imagefile/iconfile/reply.svg" alt="">

								<span>Répondre</span>

							</button>


							<!-- ===== ZONE DE RÉDACTION ===== -->

							<div class="reply-container" id="reply-container" hidden>

								<div class="reply-header">

									<img src="${ctx}/imagefile/iconfile/reply.svg" alt="">

									<strong>
										<c:out value="${replyRecipientName}" />
									</strong>

									<span class="reply-email">
										&lt;
										<c:out value="${replyRecipientEmail}" />&gt;
									</span>

								</div>


								<textarea id="reply-content" name="body" placeholder="Écrire votre réponse..." rows="5" required></textarea>


								<div class="reply-actions">

									<button type="button" id="send-reply-btn" class="send-reply-btn">

										<span>Envoyer</span>

										<img src="${ctx}/imagefile/iconfile/send.svg" alt="">

									</button>

								</div>

							</div>
						</div>
					</div>
				</div>
			</div>
			<!-- ================= COMPOSE WINDOW ================= -->

			<div class="compose-window" id="compose-window" hidden>

				<form id="compose-form" action="${ctx}/send" method="post" enctype="multipart/form-data" novalidate>

					<!-- ===== HEADER ===== -->

					<div class="compose-header">

						<h2>Nouveau message</h2>

						<button type="button" id="close-compose-btn" aria-label="Fermer">

							<img src="${ctx}/imagefile/iconfile/x.svg" alt="">

						</button>

					</div>


					<!-- ===== DESTINATAIRE ===== -->

					<div class="compose-recipient">

						<div class="recipient-label" id="recipient-label">
							Destinataire
						</div>

						<div class="recipient-input" id="recipient-input" hidden>

							<label for="recipient-email">À :</label>

							<input type="email" id="recipient-email" name="to" placeholder="Adresse e-mail">

						</div>

					</div>


					<!-- ===== OBJET ===== -->

					<div class="compose-subject">

						<input type="text" id="compose-subject" name="subject" placeholder="Objet" aria-label="Objet">

					</div>


					<!-- ===== CONTENU ===== -->

					<div class="compose-body">

						<textarea id="compose-message" name="body" placeholder="Écrire votre message..."
							aria-label="Message"></textarea>

					</div>


					<p id="compose-status" class="compose-status" role="status" aria-live="polite"></p>


					<!-- ===== FOOTER ===== -->

					<div class="compose-footer">

						<div class="compose-footer-left">

							<button type="submit" id="send-compose-btn">
								Envoyer
							</button>

							<button type="button" id="attach-file-btn" aria-label="Joindre un fichier">

								<img src="${ctx}/imagefile/iconfile/paperclip.svg" alt="">

							</button>

							<input type="file" id="compose-file" name="attachment" hidden>

							<span id="file-name"></span>

						</div>


						<button type="button" id="delete-compose-btn" aria-label="Supprimer le brouillon">

							<img src="${ctx}/imagefile/iconfile/trash.svg" alt="">

						</button>

					</div>

				</form>

			</div>
			<script>
				window.APP = { ctx: "${ctx}" };
			</script>

			<script src="${ctx}/jsfile/conversation.js" defer></script>
			<script src="${ctx}/jsfile/compose.js" defer></script>
			<script src="${ctx}/jsfile/layout.js" defer></script>
		</body>

		</html>