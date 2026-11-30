/* ========================================
   73-MAIL - SENT JAVASCRIPT
   ======================================== */


/* ========================================
   1. ELEMENTS HTML
   ======================================== */

const starButtons = document.querySelectorAll(".star-btn");

const checkboxes = document.querySelectorAll(".select-checkbox");

const selectionToolbar = document.getElementById("selection-toolbar");

const selectionCount = document.getElementById("selection-count");

const bulkDeleteButton = document.getElementById("bulk-delete-btn");


/* ========================================
   2. GESTION DES FAVORIS
   ======================================== */

starButtons.forEach(button => {

    button.addEventListener("click", (event) => {

        event.stopPropagation();

        button.classList.toggle("active");

        const isActive = button.classList.contains("active");

        button.setAttribute("aria-pressed", isActive);

        button.setAttribute(
            "aria-label",
            isActive ? "Retirer des favoris" : "Ajouter aux favoris"
        );

    });

});

/* ========================================
   3. GESTION DE LA SELECTION
   ======================================== */

checkboxes.forEach(checkbox => {

    checkbox.addEventListener("change", () => {

        updateSelection();

    });

});


/* ========================================
   4. MISE A JOUR DE LA TOOLBAR
   ======================================== */

   function updateSelection() {

       const allItems = document.querySelectorAll(".conversation-item");

       const selectedCheckboxes = document.querySelectorAll(
           ".select-checkbox:checked"
       );

       const selectedCount = selectedCheckboxes.length;

       // Mettre à jour l'apparence de chaque ligne
       allItems.forEach(item => {

           const checkbox = item.querySelector(".select-checkbox");

           item.classList.toggle("selected", checkbox.checked);

       });

       // Mettre à jour le compteur
       selectionCount.textContent = selectedCount;

       // Afficher ou masquer la toolbar
       if (selectedCount > 0) {
           selectionToolbar.classList.add("visible");
       } else {
           selectionToolbar.classList.remove("visible");
       }

   }
   
   
   /* ========================================
      5. SUPPRESSION INDIVIDUELLE
      ======================================== */

   const deleteButtons = document.querySelectorAll(".delete-btn");

   deleteButtons.forEach(button => {

       button.addEventListener("click", (event) => {

           // Empêcher le clic de remonter vers la ligne
           event.stopPropagation();

           // Récupérer la ligne du message
           const messageItem = button.closest(".conversation-item");

           // Supprimer visuellement le message
           messageItem.remove();

           // Actualiser la sélection
           updateSelection();
		   
		   
		   // Actualiser le compteur et l'état vide
		   updateSentDisplay();

       });

   });
   
   /* ========================================
      6. SUPPRESSION MULTIPLE
      ======================================== */

   if (bulkDeleteButton) {

       bulkDeleteButton.addEventListener("click", () => {

           const selectedCheckboxes = document.querySelectorAll(
               ".select-checkbox:checked"
           );

           selectedCheckboxes.forEach(checkbox => {

               const messageItem = checkbox.closest(".conversation-item");

               messageItem.remove();

           });

		   // Actualiser la sélection
		   updateSelection();

		   // Actualiser le compteur et l'état vide
		   updateSentDisplay();

       });

   }
   
   
   /* ========================================
      7. MISE A JOUR DU COMPTEUR ET ETAT VIDE
      ======================================== */

   function updateSentDisplay() {

       const conversationItems = document.querySelectorAll(
           ".conversation-item"
       );

       const sentCount = document.getElementById("sent-count");

       const conversationBox = document.querySelector(".conversation-box");

       const count = conversationItems.length;

       // Actualiser le compteur
       if (sentCount) {
		sentCount.textContent =
		count + (count > 1 ? " messages" : " message");       }

       // Afficher l'état vide
       if (count === 0) {

           conversationBox.innerHTML = `
               <div class="empty-state">
                   <p>Aucun message envoyé pour le moment.</p>
               </div>
           `;

       }

   }

/* ========================================
   8. OUVERTURE D'UN MESSAGE ENVOYE
   ======================================== */

const conversationBox = document.querySelector(".conversation-box");

if (conversationBox) {

    conversationBox.addEventListener("click", (event) => {

        const item = event.target.closest(".conversation-item");

        if (!item) return;

        // Les contrôles de sélection et les actions ne doivent pas ouvrir la ligne.
        if (event.target.closest("input, .star-btn, .delete-btn")) return;

        const destination = item.dataset.href;

        if (destination) {
            window.location.href = destination;
        }

    });

    // Permet également l'ouverture au clavier.
    conversationBox.addEventListener("keydown", (event) => {

        if (event.key !== "Enter" && event.key !== " ") return;

        const item = event.target.closest(".conversation-item");

        if (!item || event.target !== item) return;

        event.preventDefault();

        if (item.dataset.href) {
            window.location.href = item.dataset.href;
        }

    });

}
