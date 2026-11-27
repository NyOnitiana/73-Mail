(() => {
    "use strict";

    // =============================
    //       ELEMENTS HTML
    // =============================

    const composeButton = document.getElementById("open-compose-btn");
    const composeWindow = document.getElementById("compose-window");
    const composeForm = document.getElementById("compose-form");

    const closeComposeButton = document.getElementById("close-compose-btn");
    const deleteComposeButton = document.getElementById("delete-compose-btn");
    const sendButton = document.getElementById("send-compose-btn");

    const recipientLabel = document.getElementById("recipient-label");
    const recipientInput = document.getElementById("recipient-input");
    const recipientEmail = document.getElementById("recipient-email");

    const subjectInput = document.getElementById("compose-subject");
    const messageInput = document.getElementById("compose-message");

    const fileInput = document.getElementById("compose-file");
    const attachButton = document.getElementById("attach-file-btn");
    const fileName = document.getElementById("file-name");

    const statusMessage = document.getElementById("compose-status");

    let isSending = false;


    // =============================
    //       OUTILS
    // =============================

    function showStatus(text) {
        statusMessage.textContent = text;
    }

    function showRecipientInput() {
        recipientLabel.hidden = true;
        recipientInput.hidden = false;
        recipientEmail.focus();
    }

    function resetComposeForm() {
        composeForm.reset();
        fileName.textContent = "";
        showStatus("");

        recipientInput.hidden = true;
        recipientLabel.hidden = false;
    }


    // =============================
    //   OUVRIR / FERMER COMPOSE
    // =============================

    composeButton.addEventListener("click", () => {
        composeWindow.hidden = false;
    });

    // Fermer sans supprimer le brouillon
    closeComposeButton.addEventListener("click", () => {
        composeWindow.hidden = true;
    });

    // Supprimer le brouillon
    deleteComposeButton.addEventListener("click", () => {
        resetComposeForm();
        composeWindow.hidden = true;
    });


    // =============================
    //    AFFICHER DESTINATAIRE
    // =============================

    recipientLabel.addEventListener("click", showRecipientInput);


    // =============================
    //       PIECE JOINTE
    // =============================

    attachButton.addEventListener("click", () => {
        fileInput.click();
    });

    fileInput.addEventListener("change", () => {
        fileName.textContent = fileInput.files.length > 0
            ? fileInput.files[0].name
            : "";
    });


    // =============================
    //   ENVOI (validation + fetch)
    // =============================

    composeForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        // Eviter un double envoi
        if (isSending) {
            return;
        }

        const recipient = recipientEmail.value.trim();
        const subject = subjectInput.value.trim();
        const message = messageInput.value.trim();

        // Validation
        if (recipient === "") {
            showRecipientInput();
            showStatus("Veuillez saisir une adresse e-mail.");
            return;
        }

        if (!recipientEmail.checkValidity()) {
            showRecipientInput();
            showStatus("Veuillez saisir une adresse e-mail valide.");
            return;
        }

        if (subject === "") {
            subjectInput.focus();
            showStatus("Veuillez saisir l'objet du message.");
            return;
        }

        if (message === "") {
            messageInput.focus();
            showStatus("Veuillez écrire votre message.");
            return;
        }

        // Envoi
        isSending = true;
        sendButton.disabled = true;
        showStatus("Envoi en cours…");

        try {
            // Pas de Content-Type : le navigateur ajoute la boundary du multipart
            const response = await fetch(composeForm.action, {
                method: "POST",
                body: new FormData(composeForm)
            });

            if (!response.ok) {
                throw new Error("HTTP " + response.status);
            }

            // Succès : on vide et on ferme
            resetComposeForm();
            composeWindow.hidden = true;

        } catch (error) {
            console.error("Echec de l'envoi :", error);
            showStatus("Échec de l'envoi. Veuillez réessayer.");

        } finally {
            isSending = false;
            sendButton.disabled = false;
        }
    });

})();