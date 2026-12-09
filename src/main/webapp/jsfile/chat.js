/* ==========================================================
   73-MAIL - CHAT
   - Les contacts et la page viennent de ChatServlet/JSP.
   - L'historique vient de ChatHistoryServlet (fetch).
   - Les nouveaux messages passent par le WebSocket.
   ========================================================== */

(() => {
    "use strict";

    // 1. Elements de la page
    const contactsList = document.getElementById("chat-contacts");
    const chatTitle = document.getElementById("chat-title");
    const addToContactsButton = document.getElementById("add-to-contacts-btn");
    const messagesBox = document.getElementById("chat-messages");
    const emptyMessage = document.getElementById("chat-empty");
    const statusLine = document.getElementById("chat-status");
    const chatForm = document.getElementById("chat-form");
    const chatInput = document.getElementById("chat-input");
    const sendButton = document.getElementById("chat-send");
    const messageTemplate = document.getElementById("message-template");
    const addContactButton = document.getElementById("add-contact-button");
    const addContactModal = document.getElementById("add-contact-modal");
    const closeContactModal = document.getElementById("close-contact-modal");
    const addContactForm = document.getElementById("add-contact-form");
    const contactEmailInput = document.getElementById("contact-email");
    const addContactStatus = document.getElementById("add-contact-status");
    const submitContactButton = document.getElementById("submit-contact");
    const contactsEmpty = document.getElementById("contacts-empty");

    const MAX_LENGTH = 2000;
    const CTX = (window.APP && window.APP.ctx) || "";
    const ME = (window.APP && window.APP.user) || "";

    if (!ME) {
        console.error("Utilisateur absent de window.APP.user.");
        statusLine.textContent = "Vous n'êtes pas connecté. Reconnectez-vous.";
        chatInput.disabled = true;
        sendButton.disabled = true;
        return;
    }

    // 2. Etat de l'interface
    let currentUser = null;
    const savedContacts = window.APP.savedContacts || [];

    // 3. Communication avec le serveur
    const transport = {
        socket: null,
        onMessage: null,

        // Charger l'ancien historique depuis ChatHistoryServlet.
        async loadHistory(user) {
            const url = CTX + "/chat/history?with=" + encodeURIComponent(user);

            const response = await fetch(url, {
                method: "GET",
                headers: { "Accept": "application/json" },
                credentials: "same-origin"
            });

            if (!response.ok) {
                const error = new Error("HTTP " + response.status);
                error.status = response.status;
                throw error;
            }

            return response.json();
        },

        // Ouvrir la connexion permanente avec ChatEndpoint.
        connect() {
            const protocol = window.location.protocol === "https:" ? "wss://" : "ws://";
            const url = protocol + window.location.host + CTX + "/ws/chat";

            try {
                this.socket = new WebSocket(url);
            } catch (error) {
                console.error("Création WebSocket impossible :", error);
                setStatus("Impossible d'ouvrir la connexion temps réel.");
                return;
            }

            this.socket.addEventListener("open", () => {
                setStatus("Connecté au chat en temps réel.");
                console.log("WebSocket connecté.");
            });

            this.socket.addEventListener("message", event => {
                try {
                    const message = JSON.parse(event.data);

                    // Le serveur peut renvoyer une erreur sous la forme {error: "..."}.
                    if (message.error) {
                        setStatus(message.error);
                        return;
                    }

                    if (!message.from || !message.to || typeof message.text !== "string" || !message.sentAt) {
                        console.error("Format de message WebSocket inattendu :", message);
                        return;
                    }

                    if (typeof this.onMessage === "function") {
                        this.onMessage(message);
                    }
                } catch (error) {
                    console.error("Réponse WebSocket invalide :", error);
                    setStatus("Le serveur a renvoyé un message illisible.");
                }
            });

            this.socket.addEventListener("error", error => {
                console.error("Erreur WebSocket :", error);
                setStatus("Erreur de connexion temps réel. Vérifiez le serveur.");
            });

            this.socket.addEventListener("close", event => {
                console.warn("WebSocket fermé :", event.code, event.reason);
                if (event.reason === "Non connecté") {
                    setStatus("Connexion refusée : reconnectez-vous à 73-Mail.");
                } else {
                    setStatus("Connexion temps réel interrompue. Rechargez la page.");
                }
            });
        },

        // Envoyer le message au WebSocket. Le serveur l'enregistrera dans MySQL.
        send(message) {
            if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
                setStatus("Connexion au serveur en cours. Réessayez dans un instant.");
                return false;
            }

            try {
                this.socket.send(JSON.stringify(message));
                return true;
            } catch (error) {
                console.error("Envoi impossible :", error);
                setStatus("Le message n'a pas pu être envoyé.");
                return false;
            }
        }
    };

    // 3.5. Gestion de l'ajout de contact

    // Ouvrir la fenêtre d'ajout.
    function openAddContactModal() {
        addContactModal.hidden = false;
        addContactStatus.textContent = "";
        contactEmailInput.value = "";
        contactEmailInput.focus();
    }

    // Fermer la fenêtre d'ajout.
    function closeAddContactModal() {
        addContactModal.hidden = true;
        addContactForm.reset();
        addContactStatus.textContent = "";
    }

    // Ajouter visuellement un contact dans la liste.
    function displayNewContact(username) {
        // Éviter d'ajouter deux fois le même contact dans l'affichage.
        const existingContacts = contactsList.querySelectorAll(".contact-name");

        for (const contact of existingContacts) {
            if (contact.textContent.trim() === username) {
                return;
            }
        }

        const firstLetter = username.charAt(0).toLowerCase();
        const colorIndex = (firstLetter.charCodeAt(0) - 97) % 6;

        const item = document.createElement("li");
        item.className = "contact-item";

        const button = document.createElement("button");
        button.type = "button";
        button.className = "contact-btn";

        const avatar = document.createElement("span");
        avatar.className = "contact-avatar avatar-" + colorIndex;
        avatar.setAttribute("aria-hidden", "true");
        avatar.textContent = username.charAt(0).toUpperCase();

        const name = document.createElement("span");
        name.className = "contact-name";
        name.textContent = username;

        button.appendChild(avatar);
        button.appendChild(name);
        item.appendChild(button);

        contactsList.appendChild(item);

        // Masquer le message "Aucun contact".
        if (contactsEmpty) {
            contactsEmpty.hidden = true;
        }
    }

    // Envoyer l'adresse e-mail au serveur.
    async function handleAddContact(event) {
        event.preventDefault();

        const email = contactEmailInput.value.trim();

        if (!email) {
            addContactStatus.textContent = "Veuillez saisir une adresse e-mail.";
            return;
        }

        submitContactButton.disabled = true;
        addContactStatus.textContent = "Ajout en cours...";

        try {
            const response = await fetch(CTX + "/chat/add-contact", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "Accept": "text/plain"
                },
                credentials: "same-origin",
                body: new URLSearchParams({ email: email })
            });

            const result = await response.text();

            if (!response.ok) {
                addContactStatus.textContent = result || "Impossible d'ajouter ce contact.";
                return;
            }

            // Récupérer la partie avant @73mail.mg.
            const username = email.split("@")[0];

            displayNewContact(username);

            addContactStatus.textContent = result || "Contact ajouté avec succès.";

            // Fermer la fenêtre après un court instant.
            setTimeout(closeAddContactModal, 800);

        } catch (error) {
            console.error("Erreur lors de l'ajout du contact :", error);
            addContactStatus.textContent = "Erreur de communication avec le serveur.";

        } finally {
            submitContactButton.disabled = false;
        }
    }

    // 4. Fonctions d'affichage
    function setStatus(text) {
        statusLine.textContent = text;
    }

    function formatTime(isoDate) {
        return new Date(isoDate).toLocaleTimeString("fr-FR", {
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    function addMessage(message) {
        const copy = messageTemplate.content.cloneNode(true);
        const isMine = message.from === ME;

        copy.querySelector(".message").classList.add(isMine ? "sent" : "received");
        copy.querySelector(".message-bubble").textContent = message.text;

        const time = copy.querySelector(".message-time");
        time.textContent = formatTime(message.sentAt);
        time.dateTime = message.sentAt;

        messagesBox.appendChild(copy);
        messagesBox.scrollTop = messagesBox.scrollHeight;
    }

    function clearMessages() {
        messagesBox.querySelectorAll(".message").forEach(message => message.remove());
    }

    function updateEmptyState(hasMessages) {
        emptyMessage.hidden = hasMessages;
        if (!hasMessages) {
            emptyMessage.textContent = "Aucun message. Écrivez le premier !";
        }
    }

    // 5. Sélectionner un contact et charger son historique
    function updateAddToContactsButton(user) {
        const alreadySaved = savedContacts.includes(user);

        addToContactsButton.hidden = alreadySaved;
    }

    async function handleAddCurrentContact() {
        if (!currentUser) return;

        const user = currentUser;

        addToContactsButton.disabled = true;
        setStatus("Ajout du contact en cours...");

        try {
            const email = user + "@73mail.mg";

            const response = await fetch(CTX + "/chat/add-contact", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "Accept": "text/plain"
                },
                credentials: "same-origin",
                body: new URLSearchParams({ email: email })
            });

            const result = await response.text();

            if (response.ok || response.status === 409) {
                if (!savedContacts.includes(user)) {
                    savedContacts.push(user);
                }

                if (currentUser === user) {
                    updateAddToContactsButton(user);
                }

                setStatus(
                    response.ok
                        ? "Contact ajouté avec succès."
                        : "Ce contact est déjà enregistré."
                );

            } else {
                setStatus(result || "Impossible d'ajouter ce contact.");
            }

        } catch (error) {
            console.error("Erreur lors de l'ajout :", error);
            setStatus("Erreur de communication avec le serveur.");

        } finally {
            addToContactsButton.disabled = false;
        }
    }
    async function selectContact(user) {
        currentUser = user;
        setStatus("");
        chatTitle.textContent = user;
        updateAddToContactsButton(user);

        contactsList.querySelectorAll(".contact-item").forEach(item => {
            const contactName = item.querySelector(".contact-name").textContent.trim();
            item.classList.toggle("active", contactName === user);
        });

        chatInput.disabled = false;
        sendButton.disabled = false;
        chatInput.focus();

        clearMessages();
        emptyMessage.hidden = true;

        try {
            const history = await transport.loadHistory(user);
            // Ignorer une réponse si un autre contact a été choisi entre-temps.
            if (currentUser !== user) return;

            history.forEach(addMessage);
            updateEmptyState(history.length > 0);
        } catch (error) {
            console.error("Erreur historique :", error);
            if (currentUser !== user) return;

            if (error.status === 401) {
                setStatus("Session expirée. Reconnectez-vous.");
            } else {
                setStatus("Impossible de charger la discussion.");
            }
        }
    }

    // 6. Envoyer le texte saisi
    function handleSubmit(event) {
        event.preventDefault();

        if (currentUser === null) return;

        const text = chatInput.value.trim();
        if (text === "") return;

        if (text.length > MAX_LENGTH) {
            setStatus("Message trop long (" + MAX_LENGTH + " caractères maximum).");
            return;
        }

        setStatus("");
        const sent = transport.send({ to: currentUser, text: text });

        // Ne vider le champ que si le WebSocket a accepté l'envoi.
        if (sent) {
            chatInput.value = "";
            chatInput.focus();
        }
    }

    // 7. Evenements de la page
    // Ouvrir la fenêtre avec le bouton +.
    addContactButton.addEventListener("click", openAddContactModal);

    // Fermer avec le bouton Annuler.
    closeContactModal.addEventListener("click", closeAddContactModal);

    // Fermer en cliquant sur le fond sombre.
    addContactModal.addEventListener("click", event => {
        if (event.target === addContactModal) {
            closeAddContactModal();
        }
    });
    addToContactsButton.addEventListener("click", handleAddCurrentContact);

    // Envoyer le formulaire.
    addContactForm.addEventListener("submit", handleAddContact);

    contactsList.addEventListener("click", event => {
        const item = event.target.closest(".contact-item");
        if (!item) return;
        const user = item.querySelector(".contact-name").textContent.trim();
        selectContact(user);
    });

    chatForm.addEventListener("submit", handleSubmit);

    // 8. Messages reçus du WebSocket (y compris la confirmation de nos envois)
    transport.onMessage = message => {

        const other = message.from === ME ? message.to : message.from;

        // Ajouter l'interlocuteur à la liste s'il n'y figure pas.
        displayNewContact(other);

        if (other === currentUser) {
            addMessage(message);
            emptyMessage.hidden = true;
        } else {
            setStatus("Nouveau message de " + other);
        }
    };

    // Démarrer la connexion après avoir préparé les gestionnaires d'événements.
    transport.connect();
})();