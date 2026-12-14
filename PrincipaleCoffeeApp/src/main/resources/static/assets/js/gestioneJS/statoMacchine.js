$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';
    const MONITORAGGIO_BASE_URL = 'http://localhost:8081/monitoraggioCoffeApp_war_exploded';
    const $machineTableState = $('#state-list');
    const $searchName = $('#search-name');
    const $searchLocation = $('#search-location');
    const $searchStatus = $('#search-status');
    const $btnSearch = $('#btn-search');
    const $btnReset = $('#btn-reset');
    let allMachinesData = [];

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

        function updateStats() {
        const totalMachines = allMachinesData.length;
        const activeMachines = allMachinesData.filter(machine => machine.status === 'active').length;
        const inactiveMachines = allMachinesData.filter(machine => machine.status === 'inactive').length;
        const maintenanceMachines = allMachinesData.filter(machine => machine.status === 'maintenance').length;

        $('#total-machines').text(totalMachines);
        $('#active-machines').text(activeMachines);
        $('#inactive-machines').text(inactiveMachines);
        $('#maintenance-machines').text(maintenanceMachines);
    }

        function renderTable(machines) {
        $machineTableState.empty();

        if (machines.length === 0) {
            $machineTableState.append(`
                <div style="grid-column: 1/-1; text-align: center; color: #95a5a6; padding: 30px;">
                    Nessun distributore trovato con i criteri di ricerca specificati.
                </div>
            `);
            return;
        }

        machines.forEach(machine => {
            let statusClass = '';
            let statusText = '';
            if (machine.status === 'active') {
                statusClass = 'active';
                statusText = 'Attivo';
            } else if (machine.status === 'maintenance') {
                statusClass = 'maintenance';
                statusText = 'In Manutenzione';
            } else if (machine.status === 'inactive') {
                statusClass = 'inactive';
                statusText = 'Inattivo';
            }

                        function getSupplyClass(percentage) {
                if (percentage > 50) return 'high';
                if (percentage > 20) return 'medium';
                return 'low';
            }

                        let faultsColor = '#d4af37';
            if (machine.faultsCount > 0) faultsColor = '#f4d03f';
            if (machine.faultsCount > 2) faultsColor = '#c9a961';

            const card = `
                <div class="machine-card-modern">
                    <div class="distributor-card-header">
                        <div class="distributor-id-badge">${machine.id}</div>
                        <span class="status-badge ${statusClass}">${statusText}</span>
                    </div>
                    <div class="distributor-card-body">
                        <div class="machine-info-grid">
                            <div class="info-row">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                    <circle cx="12" cy="10" r="3"></circle>
                                </svg>
                                <strong>Ubicazione:</strong> ${machine.location}
                            </div>
                            <div class="info-row">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <circle cx="12" cy="12" r="10"></circle>
                                    <path d="M12 2v20M2 12h20"></path>
                                </svg>
                                <strong>Coordinate:</strong> ${machine.latitude}, ${machine.longitude}
                            </div>
                            
                        </div>
                        <div class="machine-supplies-mini">
                            <h4>Livello Forniture</h4>
                            <div class="supplies-grid-mini">
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Caffè</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.coffee)}" style="width: ${machine.coffee}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.coffee}%</span>
                                </div>
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Latte</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.milk)}" style="width: ${machine.milk}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.milk}%</span>
                                </div>
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Cioccolato</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.chocolate)}" style="width: ${machine.chocolate}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.chocolate}%</span>
                                </div>
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Zucchero</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.sugar)}" style="width: ${machine.sugar}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.sugar}%</span>
                                </div>
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Bicchieri</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.cups)}" style="width: ${machine.cups}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.cups}%</span>
                                </div>
                                <div class="supply-mini-item">
                                    <span class="supply-mini-label">Acqua</span>
                                    <div class="supply-bar-mini">
                                        <div class="supply-fill-mini ${getSupplyClass(machine.water)}" style="width: ${machine.water}%"></div>
                                    </div>
                                    <span class="supply-mini-value">${machine.water}%</span>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="machine-card-footer">
                        <button class="faults-indicator-btn" data-machine-id="${machine.id}">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
                                <line x1="12" y1="9" x2="12" y2="13"></line>
                                <line x1="12" y1="17" x2="12.01" y2="17"></line>
                            </svg>
                            <span class="faults-count">${machine.faultsCount} guast${machine.faultsCount === 1 ? 'o' : 'i'}</span>
                            <span class="details-label">• Visualizza Dettagli</span>
                        </button>
                    </div>
                </div>
            `;
            $machineTableState.append(card);
        });
    }

        function loadMachines() {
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
            allMachinesData = [];

            distributoriPrincipale.forEach(dist => {
                const datiMon = distributoriMonitoraggio.find(m => m.codiceDistributore === dist.codiceDistributore) || {};

                let statusFrontend = 'inactive';
                if (datiMon.stato === 'ATTIVO') statusFrontend = 'active';
                else if (datiMon.stato === 'IN_MANUTENZIONE') statusFrontend = 'maintenance';
                else if (datiMon.stato === 'INATTIVO') statusFrontend = 'inactive';

                const faultsCount = (dist.guasti && dist.guasti.length) ? dist.guasti.length : 0;

                allMachinesData.push({
                    id: dist.codiceDistributore,
                    location: dist.ubicazione || 'Non specificata',
                    status: statusFrontend,
                    latitude: datiMon.latitudine ? datiMon.latitudine.toFixed(6) : 'N/A',
                    longitude: datiMon.longitudine ? datiMon.longitudine.toFixed(6) : 'N/A',
                    ultimoHeartbeat: datiMon.ultimoHeartbeat || 'N/A',
                    coffee: dist.livelloCaffe || 0,
                    milk: dist.livelloLatte || 0,
                    chocolate: dist.livelloCioccolato || 0,
                    sugar: dist.livelloZucchero || 0,
                    cups: dist.livelloBicchieri || 0,
                    water: dist.livelloAcqua || 0,
                    faultsCount: faultsCount
                });
            });

            renderTable(allMachinesData);
            updateStats();
        })
        .catch(error => {
            console.error('Errore nel caricamento dei dati:', error);
            $machineTableState.html(`
                <div style="grid-column: 1/-1; padding: 20px; text-align: center; color: #dc3545;">
                    <h3>Errore di caricamento</h3>
                </div>
            `);
        });
    }

        function searchMachines() {
        const searchNameValue = $searchName.val().trim().toLowerCase();
        const searchLocationValue = $searchLocation.val().trim().toLowerCase();
        const searchStatusValue = $searchStatus.val();

        // Se tutti i campi sono vuoti, mostra tutti i distributori
        if (!searchNameValue && !searchLocationValue && !searchStatusValue) {
            renderTable(allMachinesData);
            return;
        }

        const filteredMachines = allMachinesData.filter(machine => {
            const matchName = !searchNameValue || machine.id.toLowerCase().includes(searchNameValue);
            const matchLocation = !searchLocationValue || machine.location.toLowerCase().includes(searchLocationValue);
            const matchStatus = !searchStatusValue || machine.status === searchStatusValue;

            return matchName && matchLocation && matchStatus;
        });
        renderTable(filteredMachines);
    }

        $btnSearch.on('click', function() {
        searchMachines();
        window.scrollTo({
            top: 790,
            behavior: 'smooth'
        });

    });

        $btnReset.on('click', function() {
        $searchName.val('');
        $searchLocation.val('');
        $searchStatus.val('');
        renderTable(allMachinesData);
    });

        function showMachineDetails(machineId) {

        const machine = allMachinesData.find(m => m.id === machineId);
        if (!machine) {
            return;
        }

                fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${machineId}/guasti`, {
            method: 'GET',
            mode: 'cors',
            headers: {
                'Accept': 'application/json'
            }
        })
        .then(response => response.json())
        .then(guasti => {
            displayMachineDetailsPanel(machine, guasti);
        })
        .catch(error => {
            displayMachineDetailsPanel(machine, []);
        });
    }

        function displayMachineDetailsPanel(machine, guasti) {
        $('#machine-details-panel').remove(); // se c'è pannello aperto

        function getSupplyClass(percentage) {
            if (percentage > 50) return 'high';
            if (percentage > 20) return 'medium';
            return 'low';
        }

                let guastiHTML = '';
        if (guasti.length === 0) {
            guastiHTML = '<p style="text-align: center; color: #d4af37; padding: 20px; font-weight: 600;">Nessun guasto rilevato</p>';
        } else {
            guastiHTML = guasti.map(guasto => {
                let severityClass = 'low';
                let severityText = 'Bassa';
                if (guasto.severity === 'medium') {
                    severityClass = 'medium';
                    severityText = 'Media';
                } else if (guasto.severity === 'high') {
                    severityClass = 'high';
                    severityText = 'Alta';
                } else if (guasto.severity === 'critical') {
                    severityClass = 'high';
                    severityText = 'Critica';
                }

                return `
                    <div class="guasto-item ${severityClass}">
                        <div class="guasto-header">
                            <span class="guasto-code">${guasto.faultCode}</span>
                            <span class="guasto-severity ${severityClass}">${severityText}</span>
                        </div>
                        <p class="guasto-description">${guasto.description}</p>
                        <small class="guasto-timestamp">${guasto.timestampRilevamento}</small>
                    </div>
                `;
            }).join('');
        }

        const panelHTML = `
            <div id="machine-details-panel" class="machine-details-panel">
                <div class="details-panel-header">
                    <h2>Dettagli Distributore ${machine.id}</h2>
                    <button class="btn-close-panel">✕</button>
                </div>
                <div class="details-panel-body">
                    <div class="details-section">
                        <h3>Informazioni Generali</h3>
                        <div class="info-grid">
                            <div class="info-item">
                                <strong>Codice:</strong> ${machine.id}
                            </div>
                            <div class="info-item">
                                <strong>Ubicazione:</strong> ${machine.location}
                            </div>
                            <div class="info-item">
                                <strong>Stato:</strong> 
                                <span class="status-badge ${machine.status}">
                                    ${machine.status === 'active' ? 'Attivo' : 
                                      machine.status === 'maintenance' ? 'In Manutenzione' : 'Inattivo'}
                                </span>
                            </div>
                        </div>
                    </div>

                    <div class="details-section">
                        <h3>Livello Forniture</h3>
                        <div class="supplies-detail-grid">
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Caffè</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.coffee)}" 
                                         style="width: ${machine.coffee}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.coffee}%</span>
                            </div>
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Latte</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.milk)}" 
                                         style="width: ${machine.milk}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.milk}%</span>
                            </div>
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Cioccolato</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.chocolate)}" 
                                         style="width: ${machine.chocolate}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.chocolate}%</span>
                            </div>
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Zucchero</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.sugar)}" 
                                         style="width: ${machine.sugar}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.sugar}%</span>
                            </div>
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Bicchieri</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.cups)}" 
                                         style="width: ${machine.cups}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.cups}%</span>
                            </div>
                            <div class="supply-detail-item">
                                <span class="supply-detail-label">Acqua</span>
                                <div class="supply-bar-large">
                                    <div class="supply-fill-large ${getSupplyClass(machine.water)}" 
                                         style="width: ${machine.water}%"></div>
                                </div>
                                <span class="supply-detail-value">${machine.water}%</span>
                            </div>
                        </div>
                    </div>

                    <div class="details-section">
                        <h3>Guasti Rilevati (${guasti.length})</h3>
                        <div class="guasti-list">
                            ${guastiHTML}
                        </div>
                    </div>
                </div>
            </div>
        `;

                $('body').append(panelHTML);

                $('html, body').animate({
            scrollTop: $('#machine-details-panel').offset().top - 100
        }, 500);

                $('.btn-close-panel').on('click', function() {
            $('#machine-details-panel').slideUp(300, function() {
                $(this).remove();
            });
        });
    }

    $machineTableState.on('click', '.faults-indicator-btn', function() {
        const machineId = $(this).data('machine-id');
        console.log('Click su guasti, machineId:', machineId);
        showMachineDetails(machineId);
    });

        loadMachines();
});


