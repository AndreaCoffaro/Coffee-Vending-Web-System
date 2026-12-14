$(document).ready(function() {
    const SPRING_BOOT_BASE_URL = 'http://localhost:8080';

    $('form').on('submit', function(e) {
        e.preventDefault();

        const email = $('#email').val().trim();
        const password = $('#password').val().trim();

        if (!email || !password) {
            alert('Per favore, compila tutti i campi.');
            return;
        }

        fetch(`${SPRING_BOOT_BASE_URL}/api/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify({
                email: email,
                password: password
            })
        })
            .then(response => {
                if (!response.ok) {
                    if (response.status === 401) {
                        throw new Error('Credenziali non valide');
                    }
                    throw new Error(`Errore HTTP: ${response.status}`);
                }
                return response.json();
            })
            .then(data => {
                if (data.success) {
                    window.location.href = '/cliente/dashboard.html';
                } else {
                    alert(data.message || 'Login fallito');
                }
            })
            .catch(error => {
                console.error('Errore durante il login:', error);
                alert('Errore durante il login: ' + error.message);
            });
    });
});

