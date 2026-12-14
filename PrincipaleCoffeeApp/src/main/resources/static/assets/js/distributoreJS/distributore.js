$(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';

    // Leggi il codice distributore dall'URL
    const urlParams = new URLSearchParams(window.location.search);
    const CODICE_DISTRIBUTORE = urlParams.get('codice');

    let clienteConnesso = null;
    let currentCredit = 0;
    let selectedProduct = null;
    let isPreparing = false;

    // Se non viene fornito
    if (!CODICE_DISTRIBUTORE || CODICE_DISTRIBUTORE.trim() === '') {
        alert('ERRORE: Codice distributore mancante nell\'URL!\n\nEsempio di URL corretto:\ndashboard.html?codice=DIST001');
        $('#vendingArea').hide();
        $('#idCliente').text('Errore');
        $('#nomeCliente').text('Codice distributore mancante');
        $('#creditoCliente').text('Aggiungi ?codice=DIST001 all\'URL');
        return;
    }


    $('#codiceDistributoreDisplay').text(CODICE_DISTRIBUTORE);


    //SELEZIONE ZUCCHERO
    $('.sugar-dot').click(function() {
        $('.sugar-dot').removeClass('selected');
        $(this).addClass('selected');
    });

    // DATI CLIENTE
    function caricaClienteConnesso() {

        fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/distributore/${encodeURIComponent(CODICE_DISTRIBUTORE)}`, {
            method: 'GET',
            headers: {
                'Accept': 'application/json'
            },
            cache: 'no-store'
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    if (data.cliente) {
                        clienteConnesso = data.cliente;
                        currentCredit = data.cliente.credito;
                        aggiornaInterfacciaCliente();
                        $('#vendingArea').show();
                    } else {
                        clienteConnesso = null;
                        aggiornaInterfacciaCliente();
                        $('#vendingArea').show().css({ 'pointer-events': 'none', 'opacity': '0.6' });
                    }
                } else {
                    throw new Error(data.message || 'Errore nel caricamento');
                }
            })
            .catch(err => {
                console.error('Errore nel caricamento cliente:', err);
                clienteConnesso = null;
                aggiornaInterfacciaCliente();
            });
    }

    // AGGIORNAMENTO INTERFACCIA
    function aggiornaInterfacciaCliente() {
        if (clienteConnesso) {
            // Cliente connesso
            const idDisplay = `#${String(clienteConnesso.id).padStart(4, '0')}`;
            const nomeCompleto = `${clienteConnesso.nome} ${clienteConnesso.cognome}`;

            $('#idCliente').text(idDisplay);
            $('#nomeCliente').text(nomeCompleto);
            $('#creditoCliente').text('€' + Number(currentCredit).toFixed(2));

            // Abilita il vending
            $('#vendingArea').css({ 'pointer-events': '', 'opacity': '' });
        } else {
            // Nessun cliente connesso
            $('#idCliente').text('Voglia di Caffè?');
            $('#nomeCliente').text('Connettiti dall\'app');
            $('#creditoCliente').text('Degusta la tua bevanda calda');

            // Disabilita il vending
            $('#vendingArea').css({ 'pointer-events': 'none', 'opacity': '0.6' });
        }
    }

    // SELEZIONE PRODOTTO
    $('.product-card').on('click', function() {
        if (!clienteConnesso) {
            alert('Nessun cliente connesso. Collegati dall\'app per acquistare.');
            return;
        }

        $('.product-card').removeClass('selected');
        $(this).addClass('selected');

        const $card = $(this);
        selectedProduct = {
            name: $card.find('.product-name').text().trim(),
            priceText: $card.find('.product-price').text().trim(),
            price: parseFloat($card.find('.product-price').text().trim().replace(/[^0-9,.-]+/g, '').replace(',', '.')) || 0
        };

        // Aggiorna il tasto Acquista
        const $btnAcquista = $('#btn-acquista');
        $btnAcquista.prop('disabled', false);
        $btnAcquista.text(`Acquista - ${selectedProduct.priceText}`);

        window.scrollTo({
            top: document.documentElement.scrollHeight,
            behavior: 'smooth'
        });
    });

    // ACQUISTO PRODOTTO
    $('#btn-acquista').on('click', function() {
        if (isPreparing || !selectedProduct || !clienteConnesso) return;

        const productName = selectedProduct.name;
        const price = selectedProduct.price;
        const duration = 10000;

        if (currentCredit < price) {
            alert('Credito insufficiente per ' + productName + '. Prezzo: €' + price.toFixed(2) + ', Credito: €' + currentCredit.toFixed(2));
            return;
        }

        // Scroll in alto
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });

        // Effettua l'acquisto nel database
        effettuaAcquisto(clienteConnesso.email, price, productName, duration);
    });



    function effettuaAcquisto(email, prezzo, nomeProdotto, duration) {

        // Disabilita il vending e mostra la barra di progresso PRIMA della chiamata al backend
        isPreparing = true;
        $('#message').text('Preparazione in corso...');
        $('#progressContainer').show();
        $('#progressFill').css('width', '0%');
        $('#vendingArea').addClass('disabled');
        $('#btn-acquista').prop('disabled', true);

        // Anima la barra di progresso
        const start = Date.now();
        const interval = 50;

        const timer = setInterval(() => {
            const elapsed = Date.now() - start;
            const pct = Math.min(100, (elapsed / duration) * 100);
            $('#progressFill').css('width', pct + '%');

            if (elapsed >= duration) {
                clearInterval(timer);

                // EROGAZIONE COMPLETATA
                fetch(`${SPRING_BOOT_BASE_URL}/api/clienti/acquista`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        email: email,
                        importo: prezzo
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
                            // Aggiorna il credito locale SOLO dopo il successo
                            currentCredit = data.cliente.credito;

                            // Ripristina l'interfaccia
                            $('#progressContainer').hide();
                            $('#progressFill').css('width', '0%');
                            $('#vendingArea').removeClass('disabled');
                            $('#message').text('Seleziona una bevanda');
                            $('.product-card').removeClass('selected');
                            selectedProduct = null;
                            $('#btn-acquista').prop('disabled', true).text('Seleziona un prodotto');
                            isPreparing = false;

                            // Aggiorna il display del credito
                            $('#creditoCliente').text('€' + currentCredit.toFixed(2));

                            // Alert di erogazione completata
                            alert('☕ Erogazione completata: ' + nomeProdotto + '\n-€' + prezzo.toFixed(2) + "\nCredito residuo: €" + currentCredit.toFixed(2));

                        } else {
                            throw new Error(data.message || 'Errore durante l\'acquisto');
                        }
                    })
                    .catch(error => {
                        console.error('Errore durante l\'acquisto:', error);

                        // Ripristina l'interfaccia in caso di errore
                        isPreparing = false;
                        $('#progressContainer').hide();
                        $('#progressFill').css('width', '0%');
                        $('#vendingArea').removeClass('disabled');
                        $('#message').text('Seleziona una bevanda');
                        $('.product-card').removeClass('selected');
                        selectedProduct = null;
                        $('#btn-acquista').prop('disabled', true).text('Seleziona un prodotto');

                        alert('❌ Errore durante l\'erogazione: ' + error.message + '\nIl credito NON è stato scalato.');
                    });
            }
        }, interval);
    }

    //INIZIALIZZAZIONE
    $('#vendingArea').show();

    // Caricamento iniziale
    caricaClienteConnesso();

    // Polling ogni 3 secondi per verificare se un cliente si è connesso
    setInterval(() => caricaClienteConnesso(), 3000);
});
