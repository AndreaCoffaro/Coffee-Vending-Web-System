package eu.powercoffy.progettows.security;

import eu.powercoffy.progettows.domain.Cliente;
import eu.powercoffy.progettows.domain.Gestore;
import eu.powercoffy.progettows.domain.Manutentore;
import eu.powercoffy.progettows.repository.ClienteRepository;
import eu.powercoffy.progettows.repository.GestoreRepository;
import eu.powercoffy.progettows.repository.ManutentoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*CustomUserDetailsService implementa UserDetailsService che appartiene a Spring Security
 * SI occupa di caricare i dati dell'utente dal datbase durante l'autenticazione
 * Spring Security chiama automaticamente loadUserByUsername quando un utente tenta il login*/
@Service
public class CustomUserDetailsService implements UserDetailsService { //Di Spring Security

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ManutentoreRepository manutentoreRepository;

    @Autowired
    private GestoreRepository gestoreRepository;


    //metodo chiamato automaticamente durante il login
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // crea oggetto UserDetails in base al tipo di utente trovato nel database
        Cliente cliente = clienteRepository.findByEmail(username).orElse(null);
        if (cliente != null) {
            return new CustomUserDetails(
                cliente.getEmail(),
                cliente.getPassword(),
                "ROLE_CLIENTE",
                true
            );
        }


        Manutentore manutentore = manutentoreRepository.findByUsername(username).orElse(null);
        if (manutentore != null) {
            return new CustomUserDetails(
                manutentore.getUsername(),
                manutentore.getPassword(),
                "ROLE_MANUTENTORE",
                true
            );
        }


        Gestore gestore = gestoreRepository.findByUsername(username).orElse(null);
        if (gestore != null) {
            return new CustomUserDetails(
                gestore.getUsername(),
                gestore.getPassword(),
                "ROLE_GESTORE",
                true
            );
        }


        throw new UsernameNotFoundException("Utente non trovato: " + username);
    }
}

