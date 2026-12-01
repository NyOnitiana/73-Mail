	/* =========================================
	   CONVERSATION
	========================================= */
	
	const messagesContainer = document.querySelector(".messages-container");
	const messages = messagesContainer.querySelectorAll(".message-item");
	const ctx = window.APP?.ctx || "";
	
	// =========================================
	//       UTILISATEUR CONNECTÉ
	// =========================================

	const mainBox = document.querySelector(".main-box");

	const currentUser = mainBox?.dataset.currentUser?.trim() || "";

	const currentUserEmail = currentUser.includes("@")
	    ? currentUser
	    : `${currentUser}@73mail.mg`;

	const currentUserName = currentUserEmail.split("@")[0];
	
	function asset(path) {
	    return `${ctx}/${path}`;
	}
	
	// =========================================
	//       GENERATION DES APERCUS
	// =========================================
	
	messages.forEach(message => {
	
	    const content = message.querySelector(".message-content");
	    const preview = message.querySelector(".message-preview");
	
	    if (!content || !preview) return;
	
	    const firstParagraph = content.querySelector("p");
	    const text = (firstParagraph || content).textContent.trim();
	
	    preview.textContent =
	        text.length > 110
	            ? text.substring(0, 110) + "..."
	            : text;
	
	});
	
	
	// =========================================
	//       GESTION DES MESSAGES
	// =========================================
	
	// Modifier l'état d'un message
	function setMessageState(message, isExpanded) {
	
	    const header = message.querySelector(".message-header");
	
	    message.classList.toggle("message-expanded", isExpanded);
	    message.classList.toggle("message-collapsed", !isExpanded);
	
	    message.setAttribute("aria-expanded", String(isExpanded));
	
	    if (header) {
	        header.setAttribute("aria-expanded", String(isExpanded));
	    }
	
	}
	
	
	// Préparer les en-têtes et ouvrir uniquement le dernier message
	messages.forEach((message, index) => {
	
	    const header = message.querySelector(".message-header");
	
	    if (!header) return;
	
	        // L'en-tête devient accessible au clavier
	        header.setAttribute("tabindex", "0");
	        header.setAttribute("aria-expanded", "false");
	
	    const isLastMessage = index === messages.length - 1;
	
	    setMessageState(message, isLastMessage);
	
	});
	
	
	// =========================================
	//       INTERACTIONS DES MESSAGES
	// =========================================
	
	messagesContainer.addEventListener("click", event => {
	
	    // ===== FAVORIS =====
	
	    const starButton = event.target.closest(".message-star-btn");
	
	    if (starButton) {
	
	        const isActive = starButton.classList.toggle("active");
	        const starIcon = starButton.querySelector("img");
	
	        starIcon.src = isActive
	            ? asset("imagefile/iconfile/star-filled.svg")
	            : asset("imagefile/iconfile/star.svg");
	
	        starButton.setAttribute("aria-pressed", String(isActive));
	
	        starButton.setAttribute(
	            "aria-label",
	            isActive ? "Retirer des favoris" : "Ajouter aux favoris"
	        );
	
	        return;
	    }
	
	
	    // ===== SUPPRESSION =====
	
	    const deleteButton = event.target.closest(".message-delete-btn");
	
	    if (deleteButton) {
	
	        const message = deleteButton.closest(".message-item");
	
	        if (!message) return;
	
	        const wasExpanded = message.classList.contains("message-expanded");
	
	        message.remove();
	
	        const remainingMessages =
	            messagesContainer.querySelectorAll(".message-item");
	
	        // Mettre à jour le nombre de messages
	        const messageCount = document.querySelector(".conversation-heading span");
	
	        if (messageCount) {
	            messageCount.textContent =
	                `${remainingMessages.length} message${remainingMessages.length > 1 ? "s" : ""} dans cette conversation`;
	        }
	
	        // Si le message supprimé était ouvert
	        // et qu'aucun autre message n'est ouvert,
	        // ouvrir le dernier message restant.
	        if (wasExpanded && remainingMessages.length > 0) {
	
	            const hasExpandedMessage = Array.from(remainingMessages).some(
	                item => item.classList.contains("message-expanded")
	            );
	
	            if (!hasExpandedMessage) {
	                setMessageState(
	                    remainingMessages[remainingMessages.length - 1],
	                    true
	                );
	            }
	
	        }
	
	        return;
	    }
	
	
	    // ===== OUVERTURE / FERMETURE =====
	
	    const header = event.target.closest(".message-header");
	
	    if (!header || !messagesContainer.contains(header)) return;
	
	    // Ne pas déclencher le toggle depuis les boutons d'action
	    if (event.target.closest(".message-actions")) return;
	
	    const message = header.closest(".message-item");
	
	    const isExpanded = message.classList.contains("message-expanded");
	
	    setMessageState(message, !isExpanded);
	
	});
	
	
	// =========================================
	//       NAVIGATION AU CLAVIER
	// =========================================
	
	messagesContainer.addEventListener("keydown", event => {
	
	    const header = event.target.closest(".message-header");
	
	    if (!header) return;
	
	    if (event.key === "Enter" || event.key === " ") {
	
	        event.preventDefault();
	
	        const message = header.closest(".message-item");
	
	        const isExpanded = message.classList.contains("message-expanded");
	
	        setMessageState(message, !isExpanded);
	
	    }
	
	});
	
	
	// =========================================
	//       GESTION DE LA REPONSE
	// =========================================
	
	const replySection = document.getElementById("reply-section");
	const showReplyButton = document.getElementById("show-reply-btn");
	const replyContainer = document.getElementById("reply-container");
	const replyTextarea = document.getElementById("reply-content");
	
	showReplyButton.addEventListener("click", () => {
	
	    const isOpen = replySection.classList.toggle("reply-open");
	
	    replyContainer.hidden = !isOpen;
	
	    showReplyButton.setAttribute("aria-expanded", String(isOpen));
	
	    if (isOpen) {
	        replyTextarea.focus();
	    }
	
	});
	
	// =========================================
	//       BOUTON ENVOYER
	// =========================================

	const sendReplyButton = document.getElementById("send-reply-btn");

	// Récupérer l'adresse depuis l'en-tête de la zone Répondre
	const replyEmailElement = document.querySelector(".reply-email");

	const replyRecipient = replyEmailElement
	    ? replyEmailElement.textContent.replace(/[<>]/g, "").trim()
	    : "";

	const originalSubject =
	    document.querySelector(".conversation-heading h1")?.textContent.trim() || "";

	sendReplyButton.addEventListener("click", async () => {

	    const content = replyTextarea.value.trim();

	    if (content === "") {
	        replyTextarea.focus();
	        return;
	    }

	    if (!replyRecipient) {
	        alert("Adresse du destinataire introuvable.");
	        return;
	    }

	    // Préparer le sujet de la réponse
	    const subject = originalSubject.startsWith("Re:")
	        ? originalSubject
	        : `Re: ${originalSubject}`;

	    // Empêcher les doubles clics
	    sendReplyButton.disabled = true;

	    try {

	        // Envoyer la réponse au SendServlet
	        const response = await fetch(`${ctx}/send`, {
	            method: "POST",
	            headers: {
	                "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"
	            },
	            body: new URLSearchParams({
	                to: replyRecipient,
	                subject: subject,
	                body: content
	            })
	        });

	        // Vérifier si le serveur a accepté l'envoi
	        if (!response.ok) {

	            if (response.status === 400) {
	                alert("Adresse du destinataire invalide.");
	            } else if (response.status === 401) {
	                alert("Vous devez vous reconnecter.");
	            } else {
	                alert("Erreur lors de l'envoi du message.");
	            }

	            return;
	        }

	        // =========================================
	        // L'ENVOI A RÉUSSI
	        // =========================================

	        // Créer la date actuelle
	        const now = new Date();

	        const formattedDate = now.toLocaleString("fr-FR", {
	            day: "2-digit",
	            month: "short",
	            year: "numeric",
	            hour: "2-digit",
	            minute: "2-digit"
	        });

	        // Créer le nouveau message
	        const newMessage = document.createElement("article");

	        newMessage.className = "message-item message-expanded";
	        newMessage.setAttribute("aria-expanded", "true");

	        newMessage.innerHTML = `
	            <div class="message-header">

	                <div class="sender-info">

	                    <div class="sender-avatar" data-current-avatar></div>

	                    <div class="sender-details">
	                        <strong data-current-name></strong>
	                        <span data-current-email></span>
	                    </div>

	                </div>

	                <div class="message-meta">

	                    <time datetime="${now.toISOString()}">
	                        ${formattedDate}
	                    </time>

	                    <div class="message-actions">

	                        <button type="button"
	                            class="message-star-btn"
	                            aria-label="Ajouter aux favoris"
	                            aria-pressed="false">
	                            <img src="${asset("imagefile/iconfile/star.svg")}" alt="">
	                        </button>

	                        <button type="button"
	                            class="message-delete-btn"
	                            aria-label="Supprimer ce message">
	                            <img src="${asset("imagefile/iconfile/trash.svg")}" alt="">
	                        </button>

	                    </div>

	                </div>

	            </div>

	            <div class="message-preview"></div>

	            <div class="message-content">
	                <p></p>
	            </div>
	        `;

	        // Insérer le contenu sans interpréter le texte comme HTML
	        newMessage.querySelector(".message-content p").textContent = content;

	        // Afficher l'identité de l'utilisateur connecté
	        newMessage.querySelector("[data-current-avatar]").textContent =
	            currentUserName.charAt(0).toUpperCase();

	        newMessage.querySelector("[data-current-name]").textContent =
	            currentUserName;

	        newMessage.querySelector("[data-current-email]").textContent =
	            currentUserEmail;

	        // Générer l'aperçu
	        const preview = content.length > 110
	            ? content.substring(0, 110) + "..."
	            : content;

	        newMessage.querySelector(".message-preview").textContent = preview;

	        // Préparer l'en-tête pour le clavier
	        const header = newMessage.querySelector(".message-header");

	        header.setAttribute("tabindex", "0");
	        header.setAttribute("aria-expanded", "true");

	        // Ajouter le message à la conversation
	        messagesContainer.appendChild(newMessage);

	        // Mettre à jour le nombre de messages
	        const messageCount = document.querySelector(".conversation-heading span");

	        const totalMessages =
	            messagesContainer.querySelectorAll(".message-item").length;

	        if (messageCount) {
	            messageCount.textContent =
	                `${totalMessages} messages dans cette conversation`;
	        }

	        // Vider la zone de réponse
	        replyTextarea.value = "";

	        // Faire défiler vers le nouveau message
	        newMessage.scrollIntoView({
	            behavior: "smooth",
	            block: "end"
	        });

	        alert("Réponse envoyée avec succès !");

	    } catch (error) {

	        console.error("Erreur d'envoi :", error);

	        alert("Impossible de contacter le serveur.");

	    } finally {

	        // Réactiver le bouton
	        sendReplyButton.disabled = false;

	    }

	});
	
	
	// =========================================
	// RETOUR AU DOSSIER D'ORIGINE
	// =========================================

	const backButton = document.querySelector(".back-btn");

	const currentFolder = mainBox.dataset.currentFolder || "INBOX";

	const returnUrl = currentFolder === "Sent"
	    ? `${ctx}/sent`
	    : `${ctx}/inbox`;

	backButton.addEventListener("click", () => {
	    window.location.href = returnUrl;
	});
	
	/* =========================================
	   GESTION LU / NON LU DE LA CONVERSATION
	========================================= */
	
	const conversationReadButton = document.getElementById("conversation-read-btn");
	const conversationId = document.querySelector(".main-box")?.dataset.conversationId;
	
	// Récupérer les états sauvegardés
	function getReadStates() {
	    return JSON.parse(
	        localStorage.getItem("73mail-read-states") || "{}"
	    );
	}
	
	
	// Enregistrer l'état de la conversation
	function saveConversationReadState(isRead) {
	
	    const states = getReadStates();
	
	    states[conversationId] = isRead;
	
	    localStorage.setItem(
	        "73mail-read-states",
	        JSON.stringify(states)
	    );
	
	}
	
	
	// Actualiser l'icône du bouton
	function updateConversationReadButton() {
	
	    const icon = conversationReadButton.querySelector("img");
	
	    icon.src = asset("imagefile/iconfile/mail-dot.svg");
	
	    conversationReadButton.setAttribute(
	        "aria-label",
	        "Marquer comme non lu"
	    );
	
	}
	
	
	// À l'ouverture, marquer automatiquement comme lue
	saveConversationReadState(true);
	updateConversationReadButton();
	
	
	// Au clic, marquer comme non lue et retourner à Inbox
	conversationReadButton.addEventListener("click", () => {
	
	    saveConversationReadState(false);
	
		window.location.href = returnUrl;	
	});
	
	/* =========================================
	   SUPPRESSION DE LA CONVERSATION
	========================================= */
	
	const conversationDeleteButton =
	    document.getElementById("conversation-delete-btn");
	
	conversationDeleteButton.addEventListener("click", () => {
	
	    if (!conversationId) {
	        alert("Impossible de supprimer cette conversation : identifiant indisponible.");
	        return;
	    }
	
	    const confirmed = window.confirm(
	        "Voulez-vous vraiment supprimer toute cette conversation ?"
	    );
	
	    if (!confirmed) return;
	
	    const deletedConversations = JSON.parse(
	        localStorage.getItem("73mail-deleted-conversations") || "[]"
	    );
	
	    if (!deletedConversations.includes(conversationId)) {
	        deletedConversations.push(conversationId);
	    }
	
	    localStorage.setItem(
	        "73mail-deleted-conversations",
	        JSON.stringify(deletedConversations)
	    );
	
	    window.location.href = returnUrl;
	
	});
