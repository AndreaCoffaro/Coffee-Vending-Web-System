$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';

    let isConnected = false;
    let connectedDistributorId = '';
    let currentClienteEmail = '';

    // Funzione per aggiornare lo stato di connessione visivamente
    function updateConnectionStatus() {
        const $statusDiv = $('#connection-status .status-indicator');

        if (isConnected && connectedDistributorId) {
            $statusDiv.removeClass('disconnected').addClass('connected');
            $statusDiv.find('.status-icon').text('🟢');
            $statusDiv.find('.status-text').text(`Connesso al distributore ${connectedDistributorId}`);
        } else {
            $statusDiv.removeClass('connected').addClass('disconnected');
            $statusDiv.find('.status-icon').text('🔴');
            $statusDiv.find('.status-text').text('Non connesso a nessun distributore');
        }
    }

    // Caricamento dati utente dal database via API con verifica sessione lato server
    function loadClienteDataFromAPI() {

        // Prima verifica se c'è una sessione attiva sul server
        fetch(`${SPRING_BOOT_BASE_URL}/api/auth/sessione`, {
            method: 'GET',
            headers: {
                'Accept': 'application/json'
            },
            credentials: 'include', // cookies
            cache: 'no-store'
        })
            .then(response => response.json())
            .then(sessionData => {
                if (!sessionData.isLoggedIn) {
                    $('#loginMessage').text('Sessione scaduta. Reindirizza al login in 3 secondi...').show();
                    $('#userInfo').hide();
                    setTimeout(() => {
                        window.location.href = '/cliente/accedi.html';
                    }, 3000);
                    return;
                }

                // Sessione valida, carica i dati del cliente
                const clienteEmail = sessionData.cliente.email;
                currentClienteEmail = clienteEmail;


                return fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/${encodeURIComponent(clienteEmail)}`, {
                    method: 'GET',
                    headers: {
                        'Accept': 'application/json'
                    },
                    credentials: 'include',
                    cache: 'no-store'
                });
            })
            .then(response => {
                if (!response) return; // Sessione non valida, già gestito sopra

                if (!response.ok) {
                    if (response.status === 404) {
                        throw new Error('Cliente non trovato nel database');
                    }
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (!data) return; // Sessione non valida, già gestito sopra

                if (data.success && data.cliente) {
                    const cliente = data.cliente;


                    updateUserData({
                        id: cliente.id,
                        nome: cliente.nome,
                        cognome: cliente.cognome,
                        credito: cliente.credito,
                        connesso: cliente.connesso,
                        distributoreConnesso: cliente.distributoreConnesso
                    });
                } else {
                    throw new Error(data.message || 'Errore nel caricamento dei dati');
                }
            })
            .catch(err => {
                console.error('Errore nel caricamento dati cliente:', err);
                $('#loginMessage').text(`Errore: ${err.message}`).show();
                $('#userInfo').hide();
            });
    }

    // Aggiornamento interfaccia con dati utente
    function updateUserData(user) {
        if (user.nome && user.credito !== undefined) {
            // Mostra ID cliente (con formato #XXXX se disponibile)
            const idDisplay = user.id ? `#${String(user.id).padStart(4, '0')}` : '#0000';
            $('#idCliente').text(idDisplay);

            // Mostra Nome Cognome
            const nomeCompleto = user.cognome ? `${user.nome} ${user.cognome}` : user.nome;
            $('#nomeCliente').text(nomeCompleto);

            const credito = Number(user.credito) || 0;
            $('#creditoCliente').text('€' + credito.toFixed(2));
            $('#loginMessage').hide();
            $('#userInfo').show();

            // Sincronizza stato connessione dal database
            isConnected = user.connesso || false;
            connectedDistributorId = user.distributoreConnesso || '';

            // Aggiorna l'interfaccia in base allo stato reale dal database
            if (isConnected && connectedDistributorId) {
                $('#btnToggleConnection').text('Disconnetti').removeClass('btn-primary').addClass('btn-secondary');
                $('#distributor-id').prop('disabled', true).val(connectedDistributorId);
            } else {
                $('#btnToggleConnection').text('Connetti').removeClass('btn-secondary').addClass('btn-primary');
                $('#distributor-id').prop('disabled', false);
                // Non svuotare il campo se l'utente sta digitando
                if (!$('#distributor-id').is(':focus')) {
                    $('#distributor-id').val('');
                }
            }

            updateConnectionStatus();
        } else {
            $('#loginMessage').text('Dati utente non disponibili').show();
            $('#userInfo').hide();
        }
    }

    // Toggle connessione/disconnessione distributore
    $('#btnToggleConnection').on('click', function() {
        const $input = $('#distributor-id');

        if (!$input.prop('disabled')) {
            // Connetti
            const distId = $input.val().trim();
            if (!distId) {
                alert('Inserisci un ID distributore valido');
                return;
            }

            // Verifica se l'ID distributore esiste nel database
            fetch(`${SPRING_BOOT_BASE_URL}/api/distributori/${encodeURIComponent(distId)}`, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json'
                },
                credentials: 'include'
            })
                .then(response => {
                    if (response.status === 404) {
                        throw new Error('Distributore non trovato nel database');
                    }
                    if (!response.ok) {
                        throw new Error(`Errore HTTP: ${response.status}`);
                    }
                    return response.json();
                })
                .then(distributore => {
                    // Distributore esiste, procedi con la connessione
                    return connectiDistributore(distId);
                })
                .catch(err => {
                    console.error('Errore nella verifica distributore:', err);
                    alert('Errore: ' + err.message);
                });
        } else {
            // Disconnetti
            disconnectiDistributore();
        }
    });

    // Funzione per connettere il cliente a un distributore
    function connectiDistributore(codiceDistributore) {
        fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/connetti`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify({
                email: currentClienteEmail,
                codiceDistributore: codiceDistributore
            })
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    connectedDistributorId = codiceDistributore;
                    isConnected = true;

                    // Aggiorna l'interfaccia
                    $('#btnToggleConnection').text('Disconnetti').removeClass('btn-primary').addClass('btn-secondary');
                    $('#distributor-id').prop('disabled', true);
                    updateConnectionStatus();

                    alert('Connesso al distributore ' + codiceDistributore);
                } else {
                    throw new Error(data.message || 'Errore durante la connessione');
                }
            })
            .catch(error => {
                console.error('Errore durante la connessione:', error);
                alert('Errore: ' + error.message);
            });
    }

    // Funzione per disconnettere il cliente dal distributore
    function disconnectiDistributore() {
        const previousDistributorId = connectedDistributorId;

        fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/disconnetti`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify({
                email: currentClienteEmail
            })
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    connectedDistributorId = '';
                    isConnected = false;

                    // Aggiorna l'interfaccia
                    $('#btnToggleConnection').text('Connetti').removeClass('btn-secondary').addClass('btn-primary');
                    $('#distributor-id').prop('disabled', false).val('');
                    updateConnectionStatus();

                    alert('Disconnesso dal distributore ' + previousDistributorId);
                } else {
                    throw new Error(data.message || 'Errore durante la disconnessione');
                }
            })
            .catch(error => {
                console.error('Errore durante la disconnessione:', error);
                alert('Errore: ' + error.message);
            });
    }

    // Gestione tasti per la ricarica
    $('.btn-amount').on('click', function() {
        const amount = parseFloat($(this).attr('data-amount'));

        // Popup di conferma
        if (confirm(`Confermi la ricarica di €${amount.toFixed(2)}?`)) {
            eseguiRicarica(amount);
        }
    });

    // Gestione ricarica credito personalizzata con conferma
    $('#btnRicarica').on('click', function() {
        const amountText = $('#amount').val();
        if (!amountText) {
            alert('Inserisci un importo per la ricarica.');
            return;
        }
        const amount = parseFloat(amountText);

        if (isNaN(amount) || amount < 5 || amount > 100) {
            alert('Inserisci un importo valido tra €5.00 e €100.00');
            return;
        }

        // Popup di conferma
        if (confirm(`Confermi la ricarica di €${amount.toFixed(2)}?`)) {
            eseguiRicarica(amount);
            $('#amount').val(''); // Pulisci input dopo conferma
        }
    });

    // Funzione per eseguire la ricarica credito nel database
    function eseguiRicarica(importo) {
        fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/ricarica`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify({
                email: currentClienteEmail,
                importo: importo
            })
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    // Aggiorna il credito con il nuovo valore dal server
                    const nuovoCredito = data.cliente.credito;
                    $('#creditoCliente').text('€' + nuovoCredito.toFixed(2));

                    window.scrollTo({
                        top: 0,
                        behavior: 'smooth'
                    });
                    alert('Ricarica di €' + importo.toFixed(2) + ' effettuata con successo!\nNuovo saldo: €' + nuovoCredito.toFixed(2));
                } else {
                    throw new Error(data.message || 'Errore durante la ricarica');
                }
            })
            .catch(error => {
                console.error('Errore durante la ricarica:', error);
                alert('Errore durante la ricarica: ' + error.message);
            });
    }

    // Gestione logout
    $('.btn-logout').on('click', function() {
        if (confirm('Sei sicuro di voler uscire?')) {
            // Se connesso a un distributore, disconnettilo prima del logout
            if (isConnected && connectedDistributorId && currentClienteEmail) {
                fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/disconnetti`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        email: currentClienteEmail
                    })
                })
                .then(response => response.json())
                .then(data => {
                    eseguiLogout();
                })
                .catch(error => {
                    eseguiLogout();
                });
            } else {
                eseguiLogout();
            }
        }
    });

    // Funzione helper per eseguire il logout
    function eseguiLogout() {
        fetch(`${SPRING_BOOT_BASE_URL}/api/auth/logout`, {
            method: 'POST',
            credentials: 'include'
        })
        .then(response => response.json())
        .then(data => {
            window.location.href = '/cliente/accedi.html';
        })
        .catch(error => {
            window.location.href = '/cliente/accedi.html';
        });
    }

    // Caricamento iniziale e polling ogni 10 secondi
    loadClienteDataFromAPI();
    setInterval(() => loadClienteDataFromAPI(), 10000);
});
