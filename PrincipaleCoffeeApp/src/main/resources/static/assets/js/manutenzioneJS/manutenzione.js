$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';
    const MONITORAGGIO_BASE_URL = 'http://localhost:8081/monitoraggioCoffeApp_war_exploded';

    // Carica dati manutentore dalla sessione lato server
    function loadMaintenanceUserData() {
        fetch('http://localhost:8080/api/auth/manutentore/session', {
            method: 'GET',
            credentials: 'include'
        })
            .then(response => {
                if (!response.ok) {
                    window.location.href = '/manutenzione/accedi.html';
                    return;
                }
                return response.json();
            })
            .then(data => {
                if (data && data.isLoggedIn && data.manutentore) {
                    const idDisplay = `${String(data.manutentore.id).padStart(4, '0')}`;
                    $('#idManutenzione').text('#' + idDisplay);
                    $('#nomeManutenzione').text(data.manutentore.nome + ' ' + data.manutentore.cognome);
                } else {
                    window.location.href = '/manutenzione/accedi.html';
                }
            })
            .catch(() => {
                window.location.href = '/manutenzione/accedi.html';
            });
    }

    loadMaintenanceUserData();

    // Gestione logout
    $('.btn-logout').on('click', function() {
        if (!confirm('Sei sicuro di voler uscire?')) {
            return;
        }

        fetch('http://localhost:8080/api/auth/manutentore/logout', {
            method: 'POST',
            credentials: 'include'
        })
            .then(() => {
                window.location.href = '/manutenzione/accedi.html';
            })
            .catch(() => {
                window.location.href = '/manutenzione/accedi.html';
            });
    });


    $('#verifica-stato').on('click', function() {
        const machineId = $('#machine-id-input').val().trim();

        if (!machineId) {
            alert('Per favore, inserisci un ID distributore.');
            return;
        }

        // Chiamate parallele a entrambi i servizi
        Promise.all([

            fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${encodeURIComponent(machineId)}`, {
                method: 'GET',
                credentials: 'include',
                headers: {'Accept': 'application/json'}
            }).then(response => {
                if (response.status === 404) {
                    throw new Error('NOTFOUND');
                }
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            }),


            fetch(`${MONITORAGGIO_BASE_URL}/api/mappa-distributori`, {
                method: 'GET',
                headers: {'Accept': 'application/json'}
            }).then(r => r.json()).catch(() => [])
        ])
        .then(([distributore, distributoriMonitoraggio]) => {
            console.log('Guasti nel distributore:', distributore.guasti);

            // Trova lo stato dal servizio di monitoraggio
            const datiMon = distributoriMonitoraggio.find(
                m => m.codiceDistributore === machineId
            ) || {};

            // Unisco i dati
            const distributoreCompleto = {
                ...distributore, // Questo include anche i guasti!
                stato: datiMon.stato || 'INATTIVO',
                latitudine: datiMon.latitudine,
                longitudine: datiMon.longitudine,
                ultimoHeartbeat: datiMon.ultimoHeartbeat
            };

            console.log('Distributore completo con stato:', distributoreCompleto);
            console.log('Guasti nel distributore completo:', distributoreCompleto.guasti);
            displayMachineData(distributoreCompleto);
            $('#machine-details').show();

            window.scrollTo({
                top: 650,
                behavior: 'smooth'
            });
        })
        .catch(error => {
            console.error('Errore ricerca distributore:', error);
            $('#machine-details').hide();

            if (error.message === 'NOTFOUND') {
                alert(`Il distributore con ID "${machineId}" non esiste.`);
            } else {
                alert(`Errore durante la ricerca del distributore: ${error.message}`);
            }

            $('#machine-id-input').val('');
        });
    });

    function displayMachineData(distributore) {

        const $btnMettiManutenzione = $('.btn-metti-manutenzione');
        const $btnCompletaManutenzione = $('.btn-manutenzione-completata');

        // Ripristina il testo e lo stato originale dei pulsanti
        $btnMettiManutenzione
            .prop('disabled', false)
            .html('<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align: middle; margin-right: 8px;"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"></path></svg>Metti in Manutenzione');

        $btnCompletaManutenzione
            .prop('disabled', false)
            .html('<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align: middle; margin-right: 8px;"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>Segna Manutenzione come Completata');

        $('#machine-id').text(distributore.codiceDistributore || '-');
        $('#machine-location').text(distributore.ubicazione || 'Non specificata');
        $('#machine-model').text(distributore.modello || 'Modello sconosciuto');

        let statoText = 'Non disponibile';
        let statoClass = '';
        if (distributore.stato === 'ATTIVO') {
            statoText = 'Attivo';
            statoClass = 'active';
        } else if (distributore.stato === 'INATTIVO') {
            statoText = 'Inattivo';
            statoClass = 'inactive';
        } else if (distributore.stato === 'IN_MANUTENZIONE') {
            statoText = 'In Manutenzione';
            statoClass = 'maintenance';
        }

        $('#machine-status')
            .text(statoText)
            .removeClass('active inactive maintenance')
            .addClass(statoClass);

        $('#last-maintenance').text(distributore.dataInstallazione || 'N/A');

        // FORNITURE
        const $suppliesList = $('#supplies-list').empty();

        const supplies = [
            { name: 'Caffè', level: distributore.livelloCaffe || 0 },
            { name: 'Latte', level: distributore.livelloLatte || 0 },
            { name: 'Cioccolato', level: distributore.livelloCioccolato || 0 },
            { name: 'Zucchero', level: distributore.livelloZucchero || 0 },
            { name: 'Acqua', level: distributore.livelloAcqua || 0 },
            { name: 'Bicchieri', level: distributore.livelloBicchieri || 0 }
        ];

        supplies.forEach(supply => {
            let levelClass = 'high';
            if (supply.level < 30) levelClass = 'low';
            else if (supply.level < 60) levelClass = 'medium';

            const supplyItemHtml = `
                <div class="supply-detail-item">
                    <span class="supply-detail-label">${supply.name}</span>
                    <div class="supply-bar-large">
                        <div class="supply-fill-large ${levelClass}" style="width: ${supply.level}%"></div>
                    </div>
                    <span class="supply-detail-value">${supply.level}%</span>
                </div>
            `;
            $suppliesList.append(supplyItemHtml);
        });

        // GUASTI
        const $faultsList = $('#faults-list').empty();

        if (distributore.guasti && distributore.guasti.length > 0) {
            distributore.guasti.forEach(guasto => {
                const severity = guasto.severity ? guasto.severity.toLowerCase() : 'low';

                let severityText = 'Bassa';
                if (severity === 'medium') severityText = 'Media';
                else if (severity === 'high' || severity === 'critical') severityText = 'Alta';

                const severityClass = severity === 'critical' ? 'high' : severity;

                const faultHtml = `
                    <li class="guasto-item ${severityClass}">
                        <div class="guasto-header">
                            <span class="guasto-code">${guasto.faultCode}</span>
                            <span class="guasto-severity ${severityClass}">${severityText}</span>
                        </div>
                        <p class="guasto-description">${guasto.description}</p>
                        <small class="guasto-timestamp">Rilevato: ${guasto.timestampRilevamento || 'N/A'}</small>
                    </li>
                `;
                $faultsList.append(faultHtml);
            });
        } else {
            $faultsList.append('<li style="text-align: center; color: #d4af37; padding: 20px; font-weight: 600; list-style: none;">Nessun guasto rilevato</li>');
        }


        // Nascondo entrambi i pulsanti inizialmente
        $btnMettiManutenzione.hide();
        $btnCompletaManutenzione.hide();

        if (distributore.stato === 'IN_MANUTENZIONE') {
            $btnCompletaManutenzione.show();
        } else if (distributore.stato === 'ATTIVO' || distributore.stato === 'INATTIVO') {
            $btnMettiManutenzione.show();
        }
    }

    // Gestione pulsante "Metti in Manutenzione"
    $(document).on('click', '.btn-metti-manutenzione', function() {
        const machineId = $('#machine-id').text().trim();

        if (!machineId || machineId === '-') {
            alert('Nessun distributore selezionato.');
            return;
        }

        if (!confirm(`Vuoi mettere il distributore ${machineId} in stato IN_MANUTENZIONE?\n\nQuesto bloccherà l'utilizzo del distributore fino al completamento della manutenzione.`)) {
            return;
        }

        const $button = $(this);
        $button.prop('disabled', true).text('Elaborazione...');

        // Cambia lo stato a IN_MANUTENZIONE nel servizio monitoraggio
        fetch('http://localhost:8081/monitoraggioCoffeApp_war_exploded/api/gestione-distributore', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `azione=cambiaStato&codiceDistributore=${encodeURIComponent(machineId)}&nuovoStato=IN_MANUTENZIONE`
        })
            .then(response => response.text())
            .then(xmlText => {
                const parser = new DOMParser();
                const xmlDoc = parser.parseFromString(xmlText, 'application/xml');
                const success = xmlDoc.querySelector('success')?.textContent === 'true';
                const message = xmlDoc.querySelector('message')?.textContent || 'Operazione completata';

                if (!success) {
                    throw new Error(message);
                }

                alert(`Distributore ${machineId} messo in manutenzione!\n\nOra puoi procedere con le operazioni di manutenzione e poi cliccare "Segna Manutenzione come Completata".`);

                // Ricarica i dati del distributore per aggiornare lo stato e i pulsanti
                setTimeout(() => {
                    $('#verifica-stato').click();
                }, 500);
            })
            .catch(error => {
                console.error('Errore durante il cambio stato:', error);
                alert(` ${error.message}`);

                // Ricarica i dati per ripristinare lo stato corretto
                setTimeout(() => {
                    $('#verifica-stato').click();
                }, 500);
            });
    });

            // Ripristina forniture + Risolvi guasti
        $('.btn-manutenzione-completata').on('click', function() {
        const machineId = $('#machine-id').text().trim();

        if (!machineId || machineId === '-') {
            alert('Nessun distributore selezionato.');
            return;
        }

        if (!confirm(`Confermi di aver completato la manutenzione del distributore ${machineId}?\n\nVerranno eseguite le seguenti operazioni:\n- Ripristino forniture al 100%\n- Risoluzione di tutti i guasti`)) {
            return;
        }


        const $button = $(this);
        $button.prop('disabled', true).text('Elaborazione...');

        // Ripristina le forniture al 100%
        fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${encodeURIComponent(machineId)}/ripristina-forniture`, {
            method: 'POST',
            credentials: 'include',
            headers: {
                'Content-Type': 'application/json'
            }
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {

                // Risolvi tutti i guasti
                return fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${encodeURIComponent(machineId)}/risolvi-guasti`, {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json'
                    }
                });
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {

                // Cambia lo stato a ATTIVO nel servizio monitoraggio
                return fetch('http://localhost:8081/monitoraggioCoffeApp_war_exploded/api/gestione-distributore', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded'
                    },
                    body: `azione=cambiaStato&codiceDistributore=${encodeURIComponent(machineId)}&nuovoStato=ATTIVO`
                });
            })
            .then(response => response.text())
            .then(xmlText => {
                const parser = new DOMParser();
                const xmlDoc = parser.parseFromString(xmlText, 'application/xml');
                const success = xmlDoc.querySelector('success')?.textContent === 'true';


                // Aggiorna visivamente l'interfaccia
                $('#faults-list').empty();
                $('#faults-list').append('<li style="text-align: center; color: #d4af37; padding: 20px; font-weight: 600; list-style: none;">Nessun guasto rilevato</li>');

                // Riporta le forniture al 100%
                $('.supply-fill-large').each(function() {
                    $(this).css('width', '100%');
                    $(this).removeClass('low medium').addClass('high');
                    $(this).closest('.supply-detail-item').find('.supply-detail-value').text('100%');
                });

                alert('Manutenzione completata con successo!\n\n' +
                    'Forniture ripristinate al 100%\n' +
                    'Tutti i guasti risolti\n' +
                    'Distributore riportato in stato ATTIVO');

                // Ricarica i dati del distributore per aggiornare tutto (inclusi i pulsanti)
                setTimeout(() => {
                    $('#verifica-stato').click();
                }, 1500);
            })
            .catch(error => {
                console.error('Errore durante la manutenzione:', error);
                alert(`Errore durante la manutenzione:\n${error.message}\n\nRiprova più tardi.`);

                // Ricarica i dati per ripristinare lo stato corretto
                setTimeout(() => {
                    $('#verifica-stato').click();
                }, 500);
            });
    });

    $('#machine-id-input').on('keypress', function(e) {
        if (e.which === 13) { // Tasto Invio
            $('#verifica-stato').click();
        }
    });
});


