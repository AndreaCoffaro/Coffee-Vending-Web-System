package eu.powercoffy.progettows.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/*Adatta i dati dell'utente  al formato richiesto da Spring Security che sarebbe UserDetails*/
public class CustomUserDetails implements UserDetails { // Di Spring Security

    private final String username;
    private final String password;
    private final String role;
    private final boolean enabled;

    public CustomUserDetails(String username, String password, String role, boolean enabled) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Restituisce il ruolo dell'utente
        // Spring Security richiede il prefisso "ROLE_" per i ruoli
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Account mai scaduto
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Account mai bloccato
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credenziali mai scadute
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}

