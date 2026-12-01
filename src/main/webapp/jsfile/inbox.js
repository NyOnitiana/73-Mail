/* ========================================
   73-MAIL - INBOX JAVASCRIPT
   ======================================== */
   const ctx = window.APP?.ctx || "";

   function asset(path) {
       return `${ctx}/${path}`;
   }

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

        bulkReadIcon.src = asset("imagefile/iconfile/mail-dot.svg");

        bulkReadButton.setAttribute("aria-label", "Marquer comme lu");

    } else {

        bulkReadIcon.src = asset("imagefile/iconfile/mail-dot.svg");

        bulkReadButton.setAttribute("aria-label", "Marquer comme non lu");

    }

}

/* ========================================
   MISE A JOUR DU COMPTEUR INBOX
   ======================================== */

function updateInboxCount() {

    const count = document.querySelectorAll(".conversation-item").length;

    const counter = document.getElementById("nb-box");

    counter.textContent = count + (count > 1
        ? " conversations"
        : " conversation");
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

bulkDeleteButton.addEventListener("click", async () => {

    const selectedCheckboxes = document.querySelectorAll(
        ".select-checkbox:checked"
    );

    const conversations = Array.from(selectedCheckboxes).map(checkbox =>
        checkbox.closest(".conversation-item")
    );

    if (conversations.length === 0) return;
	bulkDeleteButton.disabled = true;
	bulkDeleteButton.classList.add("is-loading");

    let errors = 0;

    for (const conversation of conversations) {

        const id = conversation.dataset.id;

        try {

            const response = await fetch(`${window.APP?.ctx || ""}/delete`, {

                method: "POST",

                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },

                body: new URLSearchParams({
                    id: id,
                    currentFolder: "INBOX"
                })

            });

            if (response.ok) {
                conversation.remove();
            } else {
                errors++;
            }

        } catch (error) {
            console.error(error);
            errors++;
        }

    }

    updateSelection();
	updateInboxCount();

    if (errors > 0) {
        alert(`${errors} mail(s) n'ont pas pu être supprimés.`);
    }
	bulkDeleteButton.disabled = false;
	bulkDeleteButton.classList.remove("is-loading");

});
/* ========================================
   8. SUPPRESSION INDIVIDUELLE
   ======================================== */

   document.querySelectorAll(".delete-btn").forEach(button => {
       button.addEventListener("click", async (e) => {
           e.stopPropagation();

           const conversation = button.closest(".conversation-item");
           const id = conversation.dataset.id;
		   button.disabled = true;
		   button.classList.add("is-loading");

           try {
               const response = await fetch(`${window.APP?.ctx || ""}/delete`, {
                   method: "POST",
                   headers: {
                       "Content-Type": "application/x-www-form-urlencoded"
                   },
                   body: new URLSearchParams({
                       id: id,
                       currentFolder: "INBOX"
                   })
               });
			   
			   console.log("Statut HTTP :", response.status);
			   console.log("Réponse reçue :", response);

               if (response.ok) {
                   conversation.remove();
                   updateSelection();
				   updateInboxCount();
               } else {
                   alert("Erreur lors de la suppression du mail.");
               }

           } catch (error) {
               console.error(error);
               alert("Impossible de contacter le serveur.");
           }
		   finally {
		       await new Promise(resolve => setTimeout(resolve, 500));

		       button.disabled = false;
		       button.classList.remove("is-loading");
		   }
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

restoreReadStates();

updateSelection();
