/* ========================================
   73-MAIL - GENERAL LAYOUT JAVASCRIPT
   ======================================== */


/* ========================================
   1. ELEMENTS HTML
   ======================================== */

const appContainer = document.querySelector(".app-container");
const sidebarToggle = document.getElementById("sidebar-toggle");


/* ========================================
   2. MEMORISATION DE L'ETAT DU SIDEBAR
   ======================================== */

if (appContainer && sidebarToggle) {

    // Récupérer l'état enregistré
    const sidebarPinned = localStorage.getItem("sidebarPinned") === "true";

    // Restaurer l'état du sidebar
    if (sidebarPinned) {
        appContainer.classList.add("sidebar-pinned");
    }

    // Mettre à jour l'état du bouton burger
    sidebarToggle.setAttribute("aria-expanded", sidebarPinned);


    /* ========================================
       3. GESTION DU MENU BURGER
       ======================================== */

    sidebarToggle.addEventListener("click", () => {

        const isPinned = appContainer.classList.toggle("sidebar-pinned");

        // Mémoriser le nouvel état
        localStorage.setItem("sidebarPinned", isPinned);

        // Mettre à jour l'accessibilité
        sidebarToggle.setAttribute("aria-expanded", isPinned);

    });

}

/* ========================================
   4. GESTION DES FENÊTRES HEADER
======================================== */

// ========================================
// ELEMENTS DU MENU PROFIL
// ========================================

const profileButton = document.getElementById("profil-button");
const profileMenu = document.getElementById("profil-menu-drop");
const closeProfileButton = document.getElementById("close-profile-menu");

// ========================================
// INITIALISATION DE L'AVATAR
// ========================================

const profileName = document.querySelector(
    ".profile-account-info strong"
);

const profileAvatarInitial = document.getElementById(
    "profile-avatar-initial"
);

if (profileName && profileAvatarInitial) {

    const username = profileName.textContent.trim();

    profileAvatarInitial.textContent = username
        ? username.charAt(0).toUpperCase()
        : "?";

}

// ========================================
// ELEMENTS DES PARAMETRES
// ========================================

const settingsButton = document.getElementById("settings-button");
const settingsPanel = document.getElementById("settings-panel");
const closeSettingsButton = document.getElementById("close-settings");

const settingsOptions = document.getElementById("settings-options");

const emailSettings = document.getElementById("email-settings");
const passwordSettings = document.getElementById("password-settings");

const settingsViewButtons = document.querySelectorAll("[data-settings-view]");
const settingsBackButtons = document.querySelectorAll("[data-settings-back]");


// ========================================
// GESTION DU MENU PROFIL
// ========================================

function openProfileMenu() {

    if (!profileMenu || !profileButton) return;

    closeSettingsPanel();

    profileMenu.hidden = false;
    profileMenu.classList.add("open");

    profileButton.setAttribute("aria-expanded", "true");

}


function closeProfileMenu() {

    if (!profileMenu || !profileButton) return;

    profileMenu.classList.remove("open");
    profileMenu.hidden = true;

    profileButton.setAttribute("aria-expanded", "false");

}


profileButton?.addEventListener("click", () => {

    const isOpen =
        profileButton.getAttribute("aria-expanded") === "true";

    if (isOpen) {
        closeProfileMenu();
    } else {
        openProfileMenu();
    }

});


closeProfileButton?.addEventListener("click", closeProfileMenu);


// ========================================
// GESTION DE LA FENETRE PARAMETRES
// ========================================

// Revenir au menu principal des paramètres

function resetSettingsView() {

    if (settingsOptions) settingsOptions.hidden = false;

    if (emailSettings) emailSettings.hidden = true;

    if (passwordSettings) passwordSettings.hidden = true;

}

// Réinitialiser les formulaires et leurs messages

function clearSettingsForms() {

    document.getElementById("change-email-form")?.reset();

    document.getElementById("change-password-form")?.reset();

    showSettingsStatus(
        document.getElementById("email-settings-status"),
        ""
    );

    showSettingsStatus(
        document.getElementById("password-settings-status"),
        ""
    );

}

// Ouvrir la fenêtre

function openSettingsPanel() {

    if (!settingsPanel || !settingsButton) return;

    closeProfileMenu();

    resetSettingsView();

    settingsPanel.hidden = false;

    settingsButton.setAttribute("aria-expanded", "true");

}


// Fermer la fenêtre

function closeSettingsPanel() {

    if (!settingsPanel || !settingsButton) return;

    settingsPanel.hidden = true;

    settingsButton.setAttribute("aria-expanded", "false");

    resetSettingsView();
	
	clearSettingsForms();

}


// Clic sur l'icône Paramètres

settingsButton?.addEventListener("click", () => {

    const isOpen = !settingsPanel.hidden;

    if (isOpen) {
        closeSettingsPanel();
    } else {
        openSettingsPanel();
    }

});


// ========================================
// NAVIGATION ENTRE LES OPTIONS
// ========================================

settingsViewButtons.forEach(button => {

    button.addEventListener("click", () => {

        const view = button.dataset.settingsView;

        settingsOptions.hidden = true;

        emailSettings.hidden = view !== "email";

        passwordSettings.hidden = view !== "password";

    });

});


// ========================================
// BOUTONS RETOUR
// ========================================

settingsBackButtons.forEach(button => {

    button.addEventListener("click", () => {

        resetSettingsView();

        clearSettingsForms();

    });

});


// Bouton fermer

closeSettingsButton?.addEventListener("click", closeSettingsPanel);


// ========================================
// CLIC A L'EXTERIEUR
// ========================================

document.addEventListener("click", event => {

    if (!event.target.closest(".profil")) {
        closeProfileMenu();
    }

    if (!event.target.closest(".settings")) {
        closeSettingsPanel();
    }

});


// ========================================
// FERMETURE AVEC ECHAP
// ========================================

document.addEventListener("keydown", event => {

    if (event.key === "Escape") {

        closeProfileMenu();

        closeSettingsPanel();

    }

});

/* ========================================
   5. VALIDATION DU FORMULAIRE EMAIL
======================================== */

const emailForm = document.getElementById("change-email-form");

const currentEmailInput = document.getElementById("current-email");
const newEmailInput = document.getElementById("new-email");
const confirmEmailInput = document.getElementById("confirm-email");

const emailStatus = document.getElementById("email-settings-status");
const saveEmailButton = document.getElementById("save-email-btn");


saveEmailButton?.addEventListener("click", () => {

	showSettingsStatus(emailStatus, "");

    // Vérifier les champs obligatoires et le format email
    if (!emailForm.reportValidity()) return;

    const currentEmail = currentEmailInput.value.trim();
    const newEmail = newEmailInput.value.trim();
    const confirmEmail = confirmEmailInput.value.trim();

    // Vérifier que la nouvelle adresse est différente
    if (newEmail === currentEmail) {

		showSettingsStatus(
		    emailStatus,
		    "La nouvelle adresse doit être différente de l'adresse actuelle.",
		    "is-error"
		);

        return;
    }

    // Vérifier la confirmation
    if (newEmail !== confirmEmail) {

		showSettingsStatus(
		    emailStatus,
		    "Les deux adresses e-mail ne correspondent pas.",
		    "is-error"
		);

        return;
    }

	showSettingsStatus(
	    emailStatus,
	    "Modification effectuee",
	    "is-success"
	);

});

/* ========================================
   AFFICHAGE DES MESSAGES DE VALIDATION
======================================== */

function showSettingsStatus(element, message, type = "") {

    if (!element) return;

    element.textContent = message;

    element.classList.remove("is-error", "is-success");

    if (type) {
        element.classList.add(type);
    }

}

/* ========================================
   6. VALIDATION DU FORMULAIRE PASSWORD
======================================== */

const passwordForm = document.getElementById("change-password-form");

const currentPasswordInput = document.getElementById("current-password");
const newPasswordInput = document.getElementById("new-password");
const confirmPasswordInput = document.getElementById("confirm-password");

const passwordStatus = document.getElementById("password-settings-status");
const savePasswordButton = document.getElementById("save-password-btn");


savePasswordButton?.addEventListener("click", () => {

    showSettingsStatus(passwordStatus, "");

    // Vérifier les champs obligatoires
    if (!passwordForm.reportValidity()) return;

    const currentPassword = currentPasswordInput.value;
    const newPassword = newPasswordInput.value;
    const confirmPassword = confirmPasswordInput.value;

    // Vérifier que le nouveau mot de passe est différent
    if (newPassword === currentPassword) {

			showSettingsStatus(
			    passwordStatus,
			    "Le nouveau mot de passe doit être différent de l'ancien.",
			    "is-error"
			);

        return;
    }

    // Vérifier la confirmation
    if (newPassword !== confirmPassword) {

			showSettingsStatus(
			    passwordStatus,
			    "Les deux mots de passe ne correspondent pas.",
			    "is-error"
			);
        return;
    }
	
	
	showSettingsStatus(
		passwordStatus,
		"Modification effectuee",
		"is-success"
	)

});