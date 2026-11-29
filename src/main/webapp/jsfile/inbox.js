/* ========================================
   73-MAIL - INBOX JAVASCRIPT
   ======================================== */


/* 1. GESTION DES FAVORIS */

const starButtons = document.querySelectorAll(".star-btn");

starButtons.forEach(button => {

    button.addEventListener("click", () => {

        button.classList.toggle("active");

        const isActive = button.classList.contains("active");

        button.setAttribute("aria-pressed", isActive);

        button.setAttribute(
            "aria-label",
            isActive ? "Retirer des favoris" : "Ajouter aux favoris"
        );

    });

});


/* 2. GESTION LU / NON LU */

const readButtons = document.querySelectorAll(".toggle-read-btn");

readButtons.forEach(button => {

    button.addEventListener("click", () => {

        const conversation = button.closest(".conversation-item");

        const isUnread = conversation.classList.contains("unread");

        // Inverser l'état
        conversation.classList.toggle("unread", !isUnread);
        conversation.classList.toggle("read", isUnread);

        // Synchroniser les icônes
        updateReadIcons();

    });

});


/* ========================================
   3. SELECTION DES CONVERSATIONS
   ======================================== */

const checkboxes = document.querySelectorAll(".select-checkbox");

const selectionToolbar = document.getElementById("selection-toolbar");
const selectionCount = document.getElementById("selection-count");

const bulkReadButton = document.getElementById("bulk-read-btn");
const bulkReadIcon = bulkReadButton.querySelector("img");

const bulkDeleteButton = document.getElementById("bulk-delete-btn");


/* ========================================
   SAUVEGARDE DE L'ETAT DES CONVERSATIONS
   ======================================== */

function saveReadState(conversation) {

    const states = JSON.parse(
        localStorage.getItem("73mail-read-states") || "{}"
    );

    states[conversation.dataset.id] =
        conversation.classList.contains("read");

    localStorage.setItem(
        "73mail-read-states",
        JSON.stringify(states)
    );

}


// Restaurer les états au chargement
function restoreReadStates() {

    const states = JSON.parse(
        localStorage.getItem("73mail-read-states") || "{}"
    );

    document.querySelectorAll(".conversation-item").forEach(conversation => {

        const id = conversation.dataset.id;

        if (!id || states[id] === undefined) return;

        conversation.classList.toggle("read", states[id]);
        conversation.classList.toggle("unread", !states[id]);

    });

}

/* ========================================
   RESTAURER LES CONVERSATIONS SUPPRIMÉES
======================================== */

function restoreDeletedConversations() {

    const deletedConversations = JSON.parse(
        localStorage.getItem("73mail-deleted-conversations") || "[]"
    );

    document.querySelectorAll(".conversation-item").forEach(conversation => {

        const id = conversation.dataset.id;

        if (deletedConversations.includes(id)) {
            conversation.remove();
        }

    });

}

/* ========================================
   SAUVEGARDE DES CONVERSATIONS SUPPRIMÉES
======================================== */

function saveDeletedConversation(conversation) {

    const id = conversation.dataset.id;

    if (!id) return;

    const deletedConversations = JSON.parse(
        localStorage.getItem("73mail-deleted-conversations") || "[]"
    );

    if (!deletedConversations.includes(id)) {

        deletedConversations.push(id);

        localStorage.setItem(
            "73mail-deleted-conversations",
            JSON.stringify(deletedConversations)
        );

    }

}

/* ========================================
   4. SYNCHRONISATION DES ICONES
   ======================================== */

function updateReadIcons() {

    // Mettre à jour les icônes individuelles
    document.querySelectorAll(".conversation-item").forEach(conversation => {

        const readButton = conversation.querySelector(".toggle-read-btn");

        if (!readButton) return;

        const icon = readButton.querySelector("img");

        const isUnread = conversation.classList.contains("unread");

        if (isUnread) {

            icon.src = asset("imagefile/iconfile/mail-open.svg");
            readButton.setAttribute("aria-label", "Marquer comme lu");

        } else {

            icon.src = asset("imagefile/iconfile/mail-dot.svg");
            readButton.setAttribute("aria-label", "Marquer comme non lu");

        }

    });


    // Mettre à jour l'icône de la toolbar
    const selectedCheckboxes = document.querySelectorAll(
        ".select-checkbox:checked"
    );

    if (selectedCheckboxes.length === 0) return;

    const hasUnread = Array.from(selectedCheckboxes).some(checkbox => {

        const conversation = checkbox.closest(".conversation-item");

        return conversation.classList.contains("unread");

    });

    if (hasUnread) {

        bulkReadIcon.src = "imagefile/iconfile/mail-open.svg";

        bulkReadButton.setAttribute("aria-label", "Marquer comme lu");

    } else {

        bulkReadIcon.src = "imagefile/iconfile/mail-dot.svg";

        bulkReadButton.setAttribute("aria-label", "Marquer comme non lu");

    }

}


/* ========================================
   5. ACTUALISATION DE LA SELECTION
   ======================================== */

function updateSelection() {

    const selectedCheckboxes = document.querySelectorAll(
        ".select-checkbox:checked"
    );

    const count = selectedCheckboxes.length;

    // Afficher ou masquer la toolbar
    selectionToolbar.classList.toggle("visible", count > 0);

    // Actualiser le compteur
    selectionCount.textContent =
        count + (count > 1
            ? " conversations sélectionnées"
            : " conversation sélectionnée");

    // Actualiser les icônes
    updateReadIcons();

}


// Écouter les changements des cases à cocher
checkboxes.forEach(checkbox => {

    checkbox.addEventListener("change", updateSelection);

});


/* ========================================
   6. ACTION GROUPEE : LU / NON LU
   ======================================== */

bulkReadButton.addEventListener("click", () => {

    const selectedCheckboxes = document.querySelectorAll(
        ".select-checkbox:checked"
    );

    const conversations = Array.from(selectedCheckboxes).map(checkbox =>
        checkbox.closest(".conversation-item")
    );

    if (conversations.length === 0) return;

    // Vérifier si au moins une conversation est non lue
    const hasUnread = conversations.some(conversation =>
        conversation.classList.contains("unread")
    );

    // Si au moins une est non lue, tout devient lu.
    // Sinon, tout devient non lu.
    const newState = hasUnread ? "read" : "unread";

    conversations.forEach(conversation => {

        conversation.classList.remove("read", "unread");

        conversation.classList.add(newState);


        // Sauvegarder le nouvel état
        saveReadState(conversation);

    });

    // Actualiser toutes les icônes
    updateReadIcons();

});


/* ========================================
   7. ACTION GROUPEE : SUPPRESSION
   ======================================== */

bulkDeleteButton.addEventListener("click", () => {

    const selectedCheckboxes = document.querySelectorAll(
        ".select-checkbox:checked"
    );

    selectedCheckboxes.forEach(checkbox => {

        const conversation = checkbox.closest(".conversation-item");

        // Enregistrer la suppression
        saveDeletedConversation(conversation);

        // Retirer la conversation de l'affichage
        conversation.remove();

    });

    // Actualiser la toolbar et le compteur
    updateSelection();

});

/* ========================================
   8. SUPPRESSION INDIVIDUELLE
   ======================================== */

const deleteButtons = document.querySelectorAll(".delete-btn");

deleteButtons.forEach(button => {

    button.addEventListener("click", () => {

        const conversation = button.closest(".conversation-item");

        if (conversation) {

            // Enregistrer la suppression
            saveDeletedConversation(conversation);

            // Retirer la conversation de l'affichage
            conversation.remove();
        }

        // Actualiser le compteur et la toolbar
        updateSelection();

    });

});

/* ========================================
   OUVRIR UNE CONVERSATION
   ======================================== */

document.querySelectorAll(".conversation-item").forEach(conversation => {

    conversation.addEventListener("click", (event) => {

        // Ignorer les clics sur les boutons et cases à cocher
        if (event.target.closest("button, input")) {
            return;
        }

        // Marquer comme lue
        conversation.classList.remove("unread");
        conversation.classList.add("read");

        // Sauvegarder le nouvel état
        saveReadState(conversation);

        // Ouvrir la conversation
        window.location.href = conversation.dataset.href;

    });

});

// Synchronisation initiale
restoreDeletedConversations();

restoreReadStates();

updateSelection();
