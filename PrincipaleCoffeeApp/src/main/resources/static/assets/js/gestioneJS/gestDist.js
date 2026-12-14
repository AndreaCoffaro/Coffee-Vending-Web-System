$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';
    const MONITORAGGIO_BASE_URL = 'http://localhost:8081/monitoraggioCoffeApp_war_exploded';

    const $machineTableBody = $('#distributor-cards');
    let allMachinesData = [];

    if ($machineTableBody.length === 0) {
        console.error('Elemento distributor-cards non trovato');
        return;
    }

    function loadGestoreInfo() {
        fetch('http://localhost:8080/api/auth/gestore/session', {
            method: 'GET',
            credentials: 'include'
        })
            .then(response => {
                if (!response.ok) {
                    window.location.href = '/gestore/accedi.html';
                    return;
                }
                return response.json();
            })
            .then(data => {
                if (data && data.isLoggedIn && data.gestore) {
                    const gestore = data.gestore;
                    $('#gestoreNomeCompleto').text(`${gestore.nome} ${gestore.cognome}`);
                    $('#gestoreUsername').text(`@${gestore.username}`);
                } else {
                    $('#gestoreNomeCompleto').text('Gestore');
                    $('#gestoreUsername').text('@guest');
                }
            })
            .catch(() => {
                $('#gestoreNomeCompleto').text('Gestore');
                $('#gestoreUsername').text('@guest');
            });
    }

    loadGestoreInfo();

    // Gestione logout
    $('.btn-logout').on('click', function() {
        if (!confirm('Sei sicuro di voler uscire?')) {
            return;
        }

        fetch('http://localhost:8080/api/auth/gestore/logout', {
            method: 'POST',
            credentials: 'include'
        })
            .then(() => {
                window.location.href = '/gestore/accedi.html';
            })
            .catch(() => {
                window.location.href = '/gestore/accedi.html';
            });
    });


        function formatDate(dateString) {
        if (!dateString) return 'N/A';
        if (typeof dateString === 'string' && dateString.match(/^\d{2}\/\d{2}\/\d{4} \d{2}:\d{2}:\d{2}$/)) {
            return dateString;
        }
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return 'N/A';

        const day = String(date.getDate()).padStart(2, '0');
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const year = date.getFullYear();
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        return `${day}/${month}/${year} ${hours}:${minutes}`;
    }

    function loadAllDistributors() {
        Promise.all([
            fetch(`${SPRING_BOOT_BASE_URL}/api/distributori`, {
                method: 'GET',
                mode: 'cors',
                credentials: 'include',
                headers: {'Accept': 'application/json'}
            }).then(r => r.json()),

            fetch(`${MONITORAGGIO_BASE_URL}/api/mappa-distributori`, {
                method: 'GET',
                mode: 'cors',
                headers: {'Accept': 'application/json'}
            }).then(r => r.json()).catch(() => [])
        ])
            .then(([distributoriPrincipale, distributoriMonitoraggio]) => {
                $machineTableBody.empty();
                allMachinesData = [];

                if (distributoriPrincipale && distributoriPrincipale.length > 0) {
                    distributoriPrincipale.forEach(dist => {
                        const datiMon = distributoriMonitoraggio.find(m => m.codiceDistributore === dist.codiceDistributore) || {};

                        let statusFrontend = 'inactive';
                        if (datiMon.stato === 'ATTIVO') statusFrontend = 'active';
                        else if (datiMon.stato === 'IN_MANUTENZIONE') statusFrontend = 'maintenance';
                        else if (datiMon.stato === 'INATTIVO') statusFrontend = 'inactive';

                        const locationDisplay = dist.ubicazione || 'Non specificata';
                        const modelDisplay = dist.modello || 'Modello sconosciuto';
                        const dataInstallazione = formatDate(dist.dataInstallazione);
                        const heartbeat = datiMon.ultimoHeartbeat ? formatDate(datiMon.ultimoHeartbeat) : 'N/A';
                        const latitudine = datiMon.latitudine || 'N/A';
                        const longitudine = datiMon.longitudine || 'N/A';

                        allMachinesData.push({
                            id: dist.codiceDistributore,
                            location: locationDisplay,
                            model: modelDisplay,
                            status: statusFrontend
                        });

                        let statusText = 'Inattivo';
                        if (statusFrontend === 'active') statusText = 'Attivo';
                        else if (statusFrontend === 'maintenance') statusText = 'In Manutenzione';

                        let buttonIcon = '';
                        if (statusFrontend === 'active') {
                            buttonIcon = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="6" y="4" width="4" height="16"></rect><rect x="14" y="4" width="4" height="16"></rect></svg>';
                        } else if (statusFrontend === 'maintenance') {
                            buttonIcon = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"></path></svg>';
                        } else {
                            buttonIcon = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="5 3 19 12 5 21 5 3"></polygon></svg>';
                        }

                        const card = `
                        <div class="distributor-card" data-id="${dist.codiceDistributore}">
                            <div class="distributor-card-header">
                                <div class="distributor-id-badge">${dist.codiceDistributore}</div>
                                <span class="status-badge ${statusFrontend}">${statusText}</span>
                            </div>
                            <div class="distributor-card-body">
                                <div class="distributor-icon">
                                    <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
                                        <line x1="8" y1="21" x2="16" y2="21"></line>
                                        <line x1="12" y1="17" x2="12" y2="21"></line>
                                    </svg>
                                </div>
                                <div class="distributor-info">
                                    <h3 class="distributor-title">${modelDisplay}</h3>
                                    <div class="distributor-details">
                                        <div class="distributor-detail-item">
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                                <circle cx="12" cy="10" r="3"></circle>
                                            </svg>
                                            <span>${locationDisplay}, ${latitudine}, ${longitudine}</span>
                                        </div>
                                        <div class="distributor-detail-item">
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                <circle cx="12" cy="12" r="10"></circle>
                                                <polyline points="12 6 12 12 16 14"></polyline>
                                            </svg>
                                            <span>${dataInstallazione}</span>
                                        </div>
                                        <div class="distributor-detail-item">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.6l-1-1a5.5 5.5 0 0 0-7.8 7.8l1 1L12 21l7.8-7.6 1-1a5.5 5.5 0 0 0 0-7.8z"></path></svg>
                                        <span>${heartbeat}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="distributor-card-footer">
                                <button class="btn-card btn-toggle" data-id="${dist.codiceDistributore}" data-stato-db="${datiMon.stato || 'INATTIVO'}">
                                    ${buttonIcon}
                                </button>
                                <button class="btn-card btn-delete" data-id="${dist.codiceDistributore}">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <polyline points="3 6 5 6 21 6"></polyline>
                                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                                    </svg>
                                </button>
                            </div>
                        </div>
                    `;

                        $machineTableBody.append(card);
                    });

                    updateStats();
                } else {
                    $machineTableBody.html('<p>Nessun distributore presente nel sistema.</p>');
                }
            })
            .catch(error => {
                console.error('Errore durante il caricamento:', error);
                $machineTableBody.html(`
                <div style="padding: 20px; text-align: center; color: #d4af37;">
                    <h3>Errore di caricamento</h3>
                </div>
            `);
            });
    }

                function updateStats() {
        const totalMachines = allMachinesData.length;
        const activeMachines = allMachinesData.filter(m => m.status === 'active').length;
        const inactiveMachines = allMachinesData.filter(m => m.status === 'inactive').length;
        const maintenanceMachines = allMachinesData.filter(m => m.status === 'maintenance').length;

        $('#total-machines').text(totalMachines);
        $('#active-machines').text(activeMachines);
        $('#inactive-machines').text(inactiveMachines);
        $('#maintenance-machines').text(maintenanceMachines);
    }

        // AGGIUNGI NUOVO DISTRIBUTORE (DUAL DATABASE)
        $('form').on('submit', function(event) {
        event.preventDefault();

        const codiceDistributore = $('#dist-id').val().trim();
        const ubicazione = $('#dist-location').val().trim();
        const modello = $('#dist-model').val();
        const statusInitial = $('#dist-status').val();

        if (!codiceDistributore || !ubicazione || !modello) {
            alert('Per favore, compila tutti i campi.');
            return;
        }

        let statoDb = 'ATTIVO';
        if (statusInitial === 'inactive') statoDb = 'INATTIVO';
        else if (statusInitial === 'maintenance') statoDb = 'IN_MANUTENZIONE';

        const latitudine = (38.0 + Math.random() * 0.2).toFixed(6);
        const longitudine = (13.3 + Math.random() * 0.2).toFixed(6);

        // Aggiungi al database principale
        fetch(`${SPRING_BOOT_BASE_URL}/api/distributori`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                codiceDistributore: codiceDistributore,
                modello: modello,
                ubicazione: ubicazione
            })
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore Spring Boot: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {

                // Aggiungi al database di monitoraggio
                return fetch(`${MONITORAGGIO_BASE_URL}/api/gestione-distributore`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded'
                    },
                    body: `azione=aggiungi&codiceDistributore=${encodeURIComponent(codiceDistributore)}&latitudine=${latitudine}&longitudine=${longitudine}&stato=${statoDb}`
                });
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    alert('Distributore aggiunto con successo a entrambi i database!');
                    $('form')[0].reset();
                    window.scrollTo({
                        top: 1000,
                        behavior: 'smooth'
                    });
                    loadAllDistributors();
                } else {
                    throw new Error(data.message || 'Operazione fallita');
                }
            })
            .catch(error => {
                console.error('Errore durante l\'aggiunta:', error);
                alert(`Errore: ${error.message}`);
            });
    });

        // ELIINA DISTRIBUTORE (DUAL DATABASE)
        $machineTableBody.on('click', '.btn-delete', function() {
        const card = $(this).closest('.distributor-card');
        const machineId = card.data('id');

        if (!confirm(`Sei sicuro di voler eliminare il distributore ${machineId}?`)) {
            return;
        }

        // Elimina dal database principale
        fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${encodeURIComponent(machineId)}`, {
            method: 'DELETE'
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore Spring Boot: ${response.status}`);
                }
                //Elimina dal database di monitoraggio
                return fetch(`${MONITORAGGIO_BASE_URL}/api/gestione-distributore`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded'
                    },
                    body: `azione=elimina&codiceDistributore=${encodeURIComponent(machineId)}`
                });
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    alert('Distributore eliminato con successo da entrambi i database!');
                    loadAllDistributors();
                    window.scrollTo({
                        top: 1000,
                        behavior: 'smooth'
                    });
                } else {
                    throw new Error(data.message || 'Operazione fallita');
                }
            })
            .catch(error => {
                console.error('Errore durante l\'eliminazione:', error);

                alert(`Errore: ${error.message}`);
            });
    });


        $machineTableBody.on('click', '.btn-toggle', function() {
        const button = $(this);
        const card = button.closest('.distributor-card');
        const machineId = card.data('id');
        const currentStatusDb = button.data('stato-db');


        let nuovoStatoDb = '';
        if (currentStatusDb === 'ATTIVO') {
            nuovoStatoDb = 'INATTIVO';
        } else if (currentStatusDb === 'INATTIVO') {
            nuovoStatoDb = 'IN_MANUTENZIONE';
        } else {
            nuovoStatoDb = 'ATTIVO';
        }


        fetch(`${MONITORAGGIO_BASE_URL}/api/gestione-distributore`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `azione=cambiaStato&codiceDistributore=${encodeURIComponent(machineId)}&nuovoStato=${nuovoStatoDb}`
        })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    loadAllDistributors();
                } else {
                    throw new Error(data.message || 'Operazione fallita');
                }
            })
            .catch(error => {
                console.error('Errore durante il cambio stato:', error);
                alert(`Errore durante il cambio stato: ${error.message}`);
            });
    });

        // CARICA DISTRIBUTORI ALL'AVVIO
        loadGestoreInfo();
    loadAllDistributors();
});

