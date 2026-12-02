
document.addEventListener("DOMContentLoaded", () => {

    const ctx = window.APP.ctx;

    const boutonCreer = document.getElementById("create-meeting");
    const boutonRejoindre = document.getElementById("join-meeting");

    const codeInput = document.getElementById("meeting-code");
    const lienReunion = document.getElementById("meeting-link");

    async function envoyer(action, code = "") {

        const donnees = new URLSearchParams();
        donnees.append("action", action);

        if (code) {
            donnees.append("code", code);
        }

        const reponse = await fetch(ctx + "/meetings", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: donnees
        });

        const resultat = await reponse.json();

        if (!reponse.ok || !resultat.success) {
            throw new Error(resultat.message || "Une erreur est survenue.");
        }

        return resultat;
    }

    boutonCreer.addEventListener("click", async () => {

        boutonCreer.disabled = true;
        lienReunion.textContent = "Création en cours...";

        try {
            const resultat = await envoyer("create");

            lienReunion.textContent =
                "Réunion créée ! Code : " + resultat.code;

        } catch (erreur) {
            lienReunion.textContent = erreur.message;
        } finally {
            boutonCreer.disabled = false;
        }
    });

    boutonRejoindre.addEventListener("click", async () => {

        const code = codeInput.value.trim();

        if (!code) {
            lienReunion.textContent = "Veuillez saisir un code.";
            return;
        }

        boutonRejoindre.disabled = true;
        lienReunion.textContent = "Connexion à la réunion...";

        try {
            const resultat = await envoyer("join", code);

            lienReunion.textContent = resultat.message;

        } catch (erreur) {
            lienReunion.textContent = erreur.message;
        } finally {
            boutonRejoindre.disabled = false;
        }
    });
});
