$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';
    const $staffCardsContainer = $('#staff-cards-container');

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
                    window.location.href = '/gestore/accedi.html';
                }
            })
            .catch(() => {
                window.location.href = '/gestore/accedi.html';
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

        function loadStaff() {
        fetch(`${SPRING_BOOT_BASE_URL}/api/manutentori`, {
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
                if (data.success && data.manutentori) {
                    $staffCardsContainer.empty();

                    data.manutentori.forEach(manutentore => {
                        const statusClass = 'active';
                        const statusText = 'Attivo';

                        const telefono = manutentore.telefono || 'Non specificato';
                        const zona = manutentore.zona || 'Non specificata';

                        const card = `
                            <div class="staff-card" data-id="${manutentore.id}">
                                <div class="staff-card-header">
                                    <div class="staff-id-badge">#${String(manutentore.id).padStart(4, '0')}</div>
                                 
                                </div>
                                <div class="staff-card-body">
                                    <div class="staff-avatar">
                                        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                            <circle cx="12" cy="7" r="4"></circle>
                                        </svg>
                                    </div>
                                    <div class="staff-info">
                                        <h4 class="staff-name">${manutentore.nome} ${manutentore.cognome}</h4>
                                        <p class="staff-username">@${manutentore.username}</p>
                                        <div class="staff-details">
                                            <div class="staff-detail-item">
                                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                                                    <polyline points="22,6 12,13 2,6"></polyline>
                                                </svg>
                                                <span>${manutentore.email}</span>
                                            </div>
                                            <div class="staff-detail-item">
                                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path>
                                                </svg>
                                                <span>${telefono}</span>
                                            </div>
                                            <div class="staff-detail-item">
                                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                                    <circle cx="12" cy="10" r="3"></circle>
                                                </svg>
                                                <span>${zona}</span>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                                <div class="staff-card-actions">
                                    <button class="btn-card btn-edit" data-id="${manutentore.id}">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                                            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                                        </svg>
                                        Modifica
                                    </button>
                                    <button class="btn-card btn-delete" data-id="${manutentore.id}">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <polyline points="3 6 5 6 21 6"></polyline>
                                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                                        </svg>
                                        Rimuovi
                                    </button>
                                </div>
                            </div>
                        `;
                        $staffCardsContainer.append(card);
                    });

                    if (data.manutentori.length === 0) {
                        $staffCardsContainer.html('<p style="text-align: center; color: #999;">Nessun manutentore presente nel sistema</p>');
                    }
                } else {
                    throw new Error(data.message || 'Errore nel caricamento');
                }
            })
            .catch(error => {
                $staffCardsContainer.html(`<p style="text-align: center; color: #dc3545;">Errore: ${error.message}</p>`);
            });
    }

        $('#add-staff-form').on('submit', function(event) {
        event.preventDefault();

        const nome = $('#staff-name').val().trim();
        const cognome = $('#staff-surname').val().trim();
        const email = $('#staff-email').val().trim();
        const phone = $('#staff-phone').val().trim();
        const password = $('#staff-password').val().trim();
        const zone = $('#staff-zone').val().trim();

        // Validazione
        if (!nome || !cognome || !email || !phone || !password || !zone) {
            alert('Per favore, compila tutti i campi.');
            return;
        }

        if (password.length < 6) {
            alert('La password deve contenere almeno 6 caratteri.');
            return;
        }

        fetch(`${SPRING_BOOT_BASE_URL}/api/manutentori`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                nome: nome,
                cognome: cognome,
                email: email,
                password: password,
                phone: phone,
                zone: zone
            })
        })
            .then(response => {
                if (!response.ok) {
                    if (response.status === 409) {
                        throw new Error('Username già registrato');
                    }
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    alert('Manutentore "' + nome + ' ' + cognome + '" aggiunto con successo!');
                    $('#add-staff-form')[0].reset();
                    loadStaff();
                } else {
                    throw new Error(data.message || 'Errore sconosciuto');
                }
            })
            .catch(error => {
                alert('Errore: ' + error.message);
            });
    });

        $staffCardsContainer.on('click', '.btn-delete', function() {
        const card = $(this).closest('.staff-card');
        const staffId = card.data('id');
        const staffName = card.find('.staff-name').text();

        if (!confirm(`Sei sicuro di voler rimuovere l'addetto "${staffName}"?`)) {
            return;
        }

        fetch(`${SPRING_BOOT_BASE_URL}/api/manutentori/${staffId}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            }
        })
            .then(response => {
                if (!response.ok) {
                    if (response.status === 404) {
                        throw new Error('Manutentore non trovato');
                    }
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    alert('Addetto "' + staffName + '" rimosso con successo!');
                    loadStaff();
                } else {
                    throw new Error(data.message || 'Errore sconosciuto');
                }
            })
            .catch(error => {
                alert('Errore: ' + error.message);
            });
    });

    // Gestione modifica addetto - Mostra form
    $staffCardsContainer.on('click', '.btn-edit', function() {
        const button = $(this);
        const card = button.closest('.staff-card');
        const staffId = card.data('id');
        const staffName = card.find('.staff-name').text();
        const currentZone = card.find('.staff-detail-item:last span').text();

                $('.edit-form-container').remove();
        $('.btn-edit').text('Modifica').removeClass('editing');

                button.text('Annulla').addClass('editing');

                const editForm = `
            <div class="edit-form-container" data-id="${staffId}">
                <div class="edit-form-header">
                    <h4>Modifica ${staffName}</h4>
                </div>
                <div class="edit-form-body">
              
                    <div class="form-group">
                        <label for="edit-zone-${staffId}">Zona Assegnata</label>
                        <input type="text" id="edit-zone-${staffId}" placeholder="es. Zona A - Edificio 1" value="${currentZone !== 'Non specificata' ? currentZone : ''}" required>
                    </div>
                    <div class="edit-form-actions">
                        <button class="btn-save-edit" data-id="${staffId}">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <polyline points="20 6 9 17 4 12"></polyline>
                            </svg>
                            Salva Modifiche
                        </button>
                        <button class="btn-cancel-edit" data-id="${staffId}">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <line x1="18" y1="6" x2="6" y2="18"></line>
                                <line x1="6" y1="6" x2="18" y2="18"></line>
                            </svg>
                            Annulla
                        </button>
                    </div>
                </div>
            </div>
        `;

                card.after(editForm);

                setTimeout(() => {
            $('.edit-form-container').get(0).scrollIntoView({ behavior: 'smooth', block: 'center' });
        }, 100);
    });

        $staffCardsContainer.on('click', '.btn-save-edit', function() {
        const staffId = $(this).data('id');
        const newZone = $(`#edit-zone-${staffId}`).val().trim();

        if (!newZone) {
            alert('Inserisci la zona da modificare.');
            return;
        }

        const updates = { zona: newZone };

        fetch(`${SPRING_BOOT_BASE_URL}/api/manutentori/${staffId}/update`, {
            method: 'PUT',
            credentials: 'include',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(updates)
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    alert('Modifiche salvate con successo!');
                    $('.edit-form-container').remove();
                    $('.btn-edit').text('Modifica').removeClass('editing');
                    loadStaff();
                } else {
                    throw new Error(data.message || 'Errore sconosciuto');
                }
            })
            .catch(error => {
                alert('Errore: ' + error.message);
            });
    });

        $staffCardsContainer.on('click', '.btn-cancel-edit', function() {
        $('.edit-form-container').remove();
        $('.btn-edit').text('Modifica').removeClass('editing');
    });

    // Chiudi form
    $staffCardsContainer.on('click', '.btn-edit.editing', function(e) {
        e.preventDefault();
        $('.edit-form-container').remove();
        $('.btn-edit').text('Modifica').removeClass('editing');
    });

        $('.btn-cancel').on('click', function() {
        $('#add-staff-form')[0].reset();
    });

        loadStaff();
});

