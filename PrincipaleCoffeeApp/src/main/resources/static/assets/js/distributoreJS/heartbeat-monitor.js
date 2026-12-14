// Leggi il codice distributore dall'URL
const urlParams = new URLSearchParams(window.location.search);
const CODICE_DISTRIBUTORE = urlParams.get('codice');

const CONFIG = {
    CODICE_DISTRIBUTORE: CODICE_DISTRIBUTORE,
    HEARTBEAT_URL: 'http://localhost:8081/monitoraggioCoffeApp_war_exploded/api/heartbeat',
    HEARTBEAT_INTERVAL: 10000, // heartbeat viene inviato ogni 10 secondi

};

function initHeartbeat() {
    // Verifica che il codice distributore sia presente
    if (!CONFIG.CODICE_DISTRIBUTORE || CONFIG.CODICE_DISTRIBUTORE.trim() === '') {
        return;
    }


    const heartbeatDistId = document.getElementById('heartbeatDistId');
    if (heartbeatDistId) {
        heartbeatDistId.textContent = CONFIG.CODICE_DISTRIBUTORE;
    }

    inviaHeartbeat(CONFIG.CODICE_DISTRIBUTORE);

    setInterval(() => {
        inviaHeartbeat(CONFIG.CODICE_DISTRIBUTORE);
    }, CONFIG.HEARTBEAT_INTERVAL);
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initHeartbeat);
} else {
    initHeartbeat();
}

async function inviaHeartbeat(codice) {
    try {
        const response = await fetch(CONFIG.HEARTBEAT_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `codiceDistributore=${encodeURIComponent(codice)}`
        });


        const data = await response.json();

        if (response.ok) {
            const success = data.success || false;
            const message = data.message || 'N/A';
            const distributore = data.distributore || 'N/A';

            console.log(`[Heartbeat] Success: ${success}, Message: ${message}, Distributore: ${distributore}`);

            const heartbeatLastTime = document.getElementById('heartbeatLastTime');
            if (heartbeatLastTime) {
                heartbeatLastTime.textContent = getCurrentTime();
            }
        } else {
            console.warn(`[Heartbeat] Errore HTTP ${response.status}: ${data.message || 'Errore sconosciuto'}`);
        }

    } catch (err) {
        console.error(`[Heartbeat] Errore connessione:`, err.message);
    }
}

function getCurrentTime() {
    const now = new Date();
    return now.toLocaleTimeString('it-IT');
}

window.heartbeatMonitor = {
    config: CONFIG,
    sendNow: () => inviaHeartbeat(CONFIG.CODICE_DISTRIBUTORE)
};

