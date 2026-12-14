$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';

    $('form').on('submit', function(e) {
        e.preventDefault();

        const nome = $('#nome').val().trim();
        const cognome = $('#cognome').val().trim();
        const email = $('#email').val().trim();
        const password = $('#password').val().trim();
        const confermaPassword = $('#conferma-password').val().trim();

        if (!nome || !cognome || !email || !password || !confermaPassword) {
            alert('Per favore, compila tutti i campi.');
            return;
        }

        if (password !== confermaPassword) {
            alert('Le password non coincidono. Riprova.');
            return;
        }

        if (password.length < 6) {
            alert('La password deve essere di almeno 6 caratteri.');
            return;
        }

        fetch(`${SPRING_BOOT_BASE_URL}/api/auth/registrazione`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                nome: nome,
                cognome: cognome,
                email: email,
                password: password
            })
        })
            .then(response => {
                if (!response.ok) {
                    if (response.status === 409) {
                        throw new Error('Email già registrata');
                    }
                    return response.json().then(data => {
                        throw new Error(data.message || 'Errore durante la registrazione');
                    });
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    alert('Registrazione completata con successo! Puoi ora effettuare il login.');
                    window.location.href = '/cliente/accedi.html';
                } else {
                    alert(data.message || 'Registrazione fallita');
                }
            })
            .catch(error => {
                console.error('Errore durante la registrazione:', error);
                alert('Errore durante la registrazione: ' + error.message);
            });
    });

    $('#email').on('blur', function() {
        const email = $(this).val().trim();

        if (email && email.includes('@')) {
            fetch(`${SPRING_BOOT_BASE_URL}/api/auth/verifica-email?email=${encodeURIComponent(email)}`)
                .then(response => response.json())
                .then(data => {
                    if (data.esiste) {
                        alert('Questa email è già registrata. Usa un\'altra email o vai al login.');
                        $('#email').val('').focus();
                    }
                })
                .catch(error => {
                    console.error('Errore verifica email:', error);
                });
        }
    });
});

