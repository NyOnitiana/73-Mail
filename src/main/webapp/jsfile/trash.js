
document.addEventListener("DOMContentLoaded", () => {

    const ctx = window.APP?.ctx || "";

    // RESTAURATION ET SUPPRESSION
    document.querySelectorAll(".conversation-item").forEach(item => {

        const id = item.dataset.id;

        // RESTAURER
        const restoreButton = item.querySelector(".restore-btn");

        restoreButton.addEventListener("click", async (event) => {

            event.preventDefault();
            event.stopPropagation();

            try {
                const response = await fetch(`${ctx}/restore`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: new URLSearchParams({ id })
                });

                if (!response.ok) {
                    throw new Error("HTTP " + response.status);
                }

                alert("Message restauré !");
                location.reload();

            } catch (error) {
                console.error(error);
                alert("Erreur lors de la restauration.");
            }
        });


        // SUPPRIMER DEFINITIVEMENT
        const deleteButton = item.querySelector(".delete-btn");

        deleteButton.addEventListener("click", async (event) => {

            event.preventDefault();
            event.stopPropagation();

            console.log("Suppression demandée pour :", id);

            if (!confirm("Supprimer définitivement ce message ?")) {
                return;
            }

            try {
                const response = await fetch(`${ctx}/delete`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: new URLSearchParams({
                        id: id,
                        currentFolder: "Trash"
                    })
                });

                console.log("Statut suppression :", response.status);

                if (!response.ok) {
                    throw new Error("HTTP " + response.status);
                }

                alert("Message supprimé définitivement !");
                location.reload();

            } catch (error) {
                console.error(error);
                alert("Erreur lors de la suppression.");
            }
        });

    });

});
