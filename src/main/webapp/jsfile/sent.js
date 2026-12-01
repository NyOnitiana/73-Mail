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

const bulkStarButton = document.getElementById("bulk-star-btn");

const bulkDeleteButton = document.getElementById("bulk-delete-btn");


/* ========================================
   2. GESTION DES FAVORIS
   ======================================== */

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

       button.addEventListener("click", async (event) => {

           event.stopPropagation();

           const messageItem = button.closest(".conversation-item");
           const id = messageItem.dataset.id;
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
                       currentFolder: "Sent"
                   })

               });

               if (response.ok) {

                   messageItem.remove();

                   updateSelection();

                   updateSentDisplay();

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
      6. SUPPRESSION MULTIPLE
      ======================================== */

   if (bulkDeleteButton) {

       bulkDeleteButton.addEventListener("click", async () => {

           const selectedCheckboxes = document.querySelectorAll(
               ".select-checkbox:checked"
           );

           const messageItems = Array.from(selectedCheckboxes).map(checkbox =>
               checkbox.closest(".conversation-item")
           );

           if (messageItems.length === 0) return;
		   bulkDeleteButton.disabled = true;
		   bulkDeleteButton.classList.add("is-loading");

           let errors = 0;

           for (const messageItem of messageItems) {

               const id = messageItem.dataset.id;

               try {

                   const response = await fetch(`${window.APP?.ctx || ""}/delete`, {

                       method: "POST",

                       headers: {
                           "Content-Type": "application/x-www-form-urlencoded"
                       },

                       body: new URLSearchParams({
                           id: id,
                           currentFolder: "Sent"
                       })

                   });

                   if (response.ok) {

                       messageItem.remove();

                   } else {

                       errors++;

                   }

               } catch (error) {

                   console.error(error);

                   errors++;

               }

           }

           updateSelection();

           updateSentDisplay();

           if (errors > 0) {

               alert(`${errors} message(s) n'ont pas pu être supprimés.`);

           }
		   bulkDeleteButton.disabled = false;
		   bulkDeleteButton.classList.remove("is-loading");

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
