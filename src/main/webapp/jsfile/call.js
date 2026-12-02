/* ==========================================
   73-MAIL - APPELS AUDIO ET VIDEO
   WebSocket + WebRTC
   ========================================== */

const ctx = window.APP?.ctx || "";
const currentUser = window.APP?.user || "";

const recipientInput = document.getElementById("recipient");
const audioButton = document.getElementById("audio-call");
const videoButton = document.getElementById("video-call");

const incomingCalls = document.getElementById("incoming-calls");
const localVideo = document.getElementById("local-video");
const remoteVideo = document.getElementById("remote-video");

const micButton = document.getElementById("toggle-mic");
const cameraButton = document.getElementById("toggle-camera");
const hangupButton = document.getElementById("hangup");

let socket = null;
let peerConnection = null;
let localStream = null;
let remoteStream = null;

let activePeer = null;
let currentMedia = null;
let pendingCandidates = [];

let callState = "idle";

/* ==========================================
   1. INTERFACE
   ========================================== */

const statusElement = document.createElement("p");
statusElement.id = "call-status";
statusElement.setAttribute("role", "status");

const callsPage = document.querySelector(".calls-page");

if (callsPage) {
    callsPage.prepend(statusElement);
}

function showStatus(message) {
    if (statusElement) {
        statusElement.textContent = message;
    }
}

function normalizeRecipient(value) {
    return value.trim().toLowerCase();
}

function setButtonsEnabled(enabled) {
    audioButton.disabled = !enabled;
    videoButton.disabled = !enabled;
}

function resetInterface() {
    if (localVideo) {
        localVideo.srcObject = null;
        localVideo.style.display = "none";
    }

    if (remoteVideo) {
        remoteVideo.srcObject = null;
        remoteVideo.style.display = "none";
    }

    if (incomingCalls) {
        incomingCalls.innerHTML = "<p>Aucun appel entrant.</p>";
    }

    setButtonsEnabled(true);

    if (micButton) micButton.disabled = true;
    if (cameraButton) cameraButton.disabled = true;
    if (hangupButton) hangupButton.disabled = true;
}

/* ==========================================
   2. CONNEXION WEBSOCKET
   ========================================== */

function connectWebSocket() {
    const protocol = window.location.protocol === "https:"
        ? "wss:"
        : "ws:";

    const wsUrl =
        protocol + "//" +
        window.location.host +
        ctx + "/call-signal";

    socket = new WebSocket(wsUrl);

    socket.addEventListener("open", () => {
        console.log("WebSocket connecté !");
        showStatus("Connecté au service d'appels.");
    });

    socket.addEventListener("message", async (event) => {
        try {
            const data = JSON.parse(event.data);
            await handleSignal(data);
        } catch (error) {
            console.error("Erreur de traitement du message :", error);
        }
    });

    socket.addEventListener("close", () => {
        console.log("WebSocket déconnecté.");
        showStatus("Connexion au service d'appels perdue.");
    });

    socket.addEventListener("error", (error) => {
        console.error("Erreur WebSocket :", error);
        showStatus("Impossible de joindre le service d'appels.");
    });
}

function sendSignal(data) {
    if (!socket || socket.readyState !== WebSocket.OPEN) {
        showStatus("Le service d'appels n'est pas connecté.");
        return false;
    }

    socket.send(JSON.stringify({
        ...data,
        to: data.to || activePeer
    }));

    return true;
}

connectWebSocket();

/* ==========================================
   3. DEMANDER UN APPEL
   ========================================== */

function startCall(mediaType) {
    if (callState !== "idle") {
        showStatus("Un appel est déjà en cours.");
        return;
    }

    const recipient = normalizeRecipient(recipientInput.value);

    if (!recipient) {
        showStatus("Saisis l'identifiant du correspondant.");
        recipientInput.focus();
        return;
    }

    if (recipient === currentUser) {
        showStatus("Tu ne peux pas t'appeler toi-même.");
        return;
    }

    if (!socket || socket.readyState !== WebSocket.OPEN) {
        showStatus("Attends la connexion au service d'appels.");
        return;
    }

    activePeer = recipient;
    currentMedia = mediaType;
    callState = "calling";

    setButtonsEnabled(false);
    if (hangupButton) hangupButton.disabled = false;

    const sent = sendSignal({
        to: activePeer,
        type: "call",
        media: mediaType
    });

    if (!sent) {
        resetCall(false);
        return;
    }

    showStatus("Appel envoyé à " + activePeer + "...");
}

/* ==========================================
   4. TRAITEMENT DES MESSAGES
   ========================================== */

async function handleSignal(data) {
    switch (data.type) {

        case "call":
            receiveCall(data);
            break;

        case "accept":
            await handleAccept();
            break;

        case "reject":
            showStatus("Ton correspondant a refusé l'appel.");
            resetCall(false);
            break;

        case "offer":
            await handleOffer(data);
            break;

        case "answer":
            await handleAnswer(data);
            break;

        case "ice-candidate":
            await handleIceCandidate(data);
            break;

        case "hangup":
            showStatus("Ton correspondant a terminé l'appel.");
            resetCall(false);
            break;

        default:
            console.warn("Type de message inconnu :", data.type);
    }
}

/* ==========================================
   5. RECEVOIR UN APPEL
   ========================================== */

function receiveCall(data) {
    if (callState !== "idle") {
        sendSignal({
            to: data.from,
            type: "reject"
        });

        return;
    }

    activePeer = data.from;
    currentMedia = data.media === "video" ? "video" : "audio";
    callState = "incoming";

    setButtonsEnabled(false);

    if (hangupButton) hangupButton.disabled = false;

    incomingCalls.innerHTML = "";

    const message = document.createElement("p");
    message.textContent =
        activePeer + " t'appelle (" + currentMedia + ").";

    const acceptButton = document.createElement("button");
    acceptButton.type = "button";
    acceptButton.textContent = "Accepter";

    const rejectButton = document.createElement("button");
    rejectButton.type = "button";
    rejectButton.textContent = "Refuser";

    acceptButton.addEventListener("click", () => {
        acceptCall();
    });

    rejectButton.addEventListener("click", () => {
        sendSignal({
            to: activePeer,
            type: "reject"
        });

        resetCall(false);
        showStatus("Appel refusé.");
    });

    incomingCalls.append(message, acceptButton, rejectButton);

    showStatus("Appel entrant de " + activePeer);
}

/* ==========================================
   6. ACCEPTER UN APPEL
   ========================================== */

function acceptCall() {
    if (callState !== "incoming") return;

    if (!sendSignal({
        to: activePeer,
        type: "accept"
    })) {
        resetCall(false);
        return;
    }

    callState = "connecting";

    incomingCalls.innerHTML = "<p>Connexion à l'appel...</p>";

    showStatus("Appel accepté. Connexion en cours...");
}

/* ==========================================
   7. ACCEPTER LA REPONSE DU CORRESPONDANT
   ========================================== */

async function handleAccept() {
    if (callState !== "calling") return;

    try {
        callState = "connecting";

        await prepareMedia();
        createPeerConnection();

        const offer = await peerConnection.createOffer();

        await peerConnection.setLocalDescription(offer);

        sendSignal({
            to: activePeer,
            type: "offer",
            offer: peerConnection.localDescription
        });

        showStatus("Établissement de l'appel...");
    } catch (error) {
        console.error("Erreur lors de la création de l'offre :", error);
        showStatus("Impossible de démarrer l'appel.");
        resetCall(true);
    }
}

/* ==========================================
   8. MICRO ET CAMERA
   ========================================== */

async function prepareMedia() {
    if (localStream) return;

    const constraints = {
        audio: true,
        video: currentMedia === "video"
    };

    localStream = await navigator.mediaDevices.getUserMedia(constraints);

    if (localVideo) {
        localVideo.srcObject = localStream;
        localVideo.style.display =
            currentMedia === "video" ? "block" : "none";
    }

    if (micButton) micButton.disabled = false;

    if (cameraButton) {
        cameraButton.disabled = currentMedia !== "video";
    }
}

/* ==========================================
   9. CREER LA CONNEXION WEBRTC
   ========================================== */

function createPeerConnection() {
    if (peerConnection) return;

    peerConnection = new RTCPeerConnection({
        iceServers: [
            {
                urls: "stun:stun.l.google.com:19302"
            }
        ]
    });

    localStream.getTracks().forEach(track => {
        peerConnection.addTrack(track, localStream);
    });

    peerConnection.onicecandidate = (event) => {
        if (event.candidate && activePeer) {
            sendSignal({
                to: activePeer,
                type: "ice-candidate",
                candidate: event.candidate
            });
        }
    };

    peerConnection.ontrack = (event) => {
        if (!remoteStream) {
            remoteStream = new MediaStream();
        }

        remoteStream.addTrack(event.track);

        if (remoteVideo) {
            remoteVideo.srcObject = remoteStream;

            remoteVideo.style.display =
                currentMedia === "video" ? "block" : "none";

            remoteVideo.play().catch(error => {
                console.warn("Lecture du flux distant :", error);
            });
        }
    };

    peerConnection.onconnectionstatechange = () => {
        console.log(
            "État WebRTC :",
            peerConnection.connectionState
        );

        if (peerConnection.connectionState === "connected") {
            callState = "active";
            showStatus("Appel connecté avec " + activePeer);
        }

        if (
            peerConnection.connectionState === "failed" ||
            peerConnection.connectionState === "closed"
        ) {
            showStatus("La connexion de l'appel a échoué.");
        }

        if (peerConnection.connectionState === "disconnected") {
            showStatus("Connexion interrompue. Tentative de rétablissement...");
        }
    };
}

/* ==========================================
   10. RECEVOIR UNE OFFER
   ========================================== */

async function handleOffer(data) {
    try {
        if (callState !== "connecting") return;

        await prepareMedia();
        createPeerConnection();

        await peerConnection.setRemoteDescription(
            new RTCSessionDescription(data.offer)
        );

        await flushIceCandidates();

        const answer = await peerConnection.createAnswer();

        await peerConnection.setLocalDescription(answer);

        sendSignal({
            to: activePeer,
            type: "answer",
            answer: peerConnection.localDescription
        });

        showStatus("Réponse envoyée. Connexion en cours...");
    } catch (error) {
        console.error("Erreur lors du traitement de l'offre :", error);
        showStatus("Impossible de rejoindre l'appel.");
        resetCall(true);
    }
}

/* ==========================================
   11. RECEVOIR UNE ANSWER
   ========================================== */

async function handleAnswer(data) {
    if (!peerConnection) return;

    try {
        await peerConnection.setRemoteDescription(
            new RTCSessionDescription(data.answer)
        );

        await flushIceCandidates();

        showStatus("Réponse reçue. Connexion en cours...");
    } catch (error) {
        console.error("Erreur lors du traitement de la réponse :", error);
    }
}

/* ==========================================
   12. CANDIDATS ICE
   ========================================== */

async function handleIceCandidate(data) {
    if (!data.candidate) return;

    try {
        const candidate = new RTCIceCandidate(data.candidate);

        if (
            !peerConnection ||
            !peerConnection.remoteDescription
        ) {
            pendingCandidates.push(candidate);
            return;
        }

        await peerConnection.addIceCandidate(candidate);
    } catch (error) {
        console.error("Erreur ICE :", error);
    }
}

async function flushIceCandidates() {
    if (!peerConnection || !peerConnection.remoteDescription) {
        return;
    }

    for (const candidate of pendingCandidates) {
        await peerConnection.addIceCandidate(candidate);
    }

    pendingCandidates = [];
}

/* ==========================================
   13. CONTROLES MICRO ET CAMERA
   ========================================== */

if (micButton) {
    micButton.disabled = true;

    micButton.addEventListener("click", () => {
        if (!localStream) return;

        const audioTracks = localStream.getAudioTracks();

        audioTracks.forEach(track => {
            track.enabled = !track.enabled;
        });

        const enabled = audioTracks.some(track => track.enabled);

        micButton.textContent = enabled
            ? "Désactiver le micro"
            : "Activer le micro";
    });
}

if (cameraButton) {
    cameraButton.disabled = true;

    cameraButton.addEventListener("click", () => {
        if (!localStream) return;

        const videoTracks = localStream.getVideoTracks();

        videoTracks.forEach(track => {
            track.enabled = !track.enabled;
        });

        const enabled = videoTracks.some(track => track.enabled);

        cameraButton.textContent = enabled
            ? "Désactiver la caméra"
            : "Activer la caméra";
    });
}

/* ==========================================
   14. TERMINER UN APPEL
   ========================================== */

function resetCall(notify = false) {
    if (notify && activePeer) {
        sendSignal({
            to: activePeer,
            type: "hangup"
        });
    }

    if (peerConnection) {
        peerConnection.close();
        peerConnection = null;
    }

    if (localStream) {
        localStream.getTracks().forEach(track => track.stop());
        localStream = null;
    }

    if (remoteStream) {
        remoteStream.getTracks().forEach(track => track.stop());
        remoteStream = null;
    }

    pendingCandidates = [];

    activePeer = null;
    currentMedia = null;
    callState = "idle";

    resetInterface();

    if (micButton) micButton.textContent = "Micro";
    if (cameraButton) cameraButton.textContent = "Caméra";
}

if (hangupButton) {
    hangupButton.disabled = true;

    hangupButton.addEventListener("click", () => {
        resetCall(true);
        showStatus("Appel terminé.");
    });
}

/* ==========================================
   15. BOUTONS D'APPEL
   ========================================== */

if (audioButton) {
    audioButton.addEventListener("click", () => {
        startCall("audio");
    });
}

if (videoButton) {
    videoButton.addEventListener("click", () => {
        startCall("video");
    });
}

/* ==========================================
   16. FERMETURE DE LA PAGE
   ========================================== */

window.addEventListener("beforeunload", () => {
    if (localStream) {
        localStream.getTracks().forEach(track => track.stop());
    }

    if (peerConnection) {
        peerConnection.close();
    }
});