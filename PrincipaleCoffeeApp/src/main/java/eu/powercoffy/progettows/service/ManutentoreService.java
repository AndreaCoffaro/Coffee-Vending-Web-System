package eu.powercoffy.progettows.service;

import eu.powercoffy.progettows.domain.Manutentore;
import eu.powercoffy.progettows.repository.ManutentoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Service
@Transactional
public class ManutentoreService {

    @Autowired
    private ManutentoreRepository manutentoreRepository;


    public ManutentoreRepository getManutentoreRepository() {
        return manutentoreRepository;
    }


    public Manutentore registraManutentore(String username, String nome, String cognome, String email, String password, String telefono, String zona) {
        if (manutentoreRepository.existsByUsername(username)) {
            throw new RuntimeException("Username già registrato");
        }

        if (manutentoreRepository.existsByEmail(email)) {
            throw new RuntimeException("Email già registrata");
        }

        Manutentore manutentore = new Manutentore(username, nome, cognome, email, password);
        manutentore.setTelefono(telefono);
        manutentore.setZona(zona);

        return manutentoreRepository.save(manutentore);
    }

    public Optional<Manutentore> getManutentoreById(Long id) {
        return manutentoreRepository.findById(id);
    }

    public Optional<Manutentore> getManutentoreByUsername(String username) {
        return manutentoreRepository.findByUsername(username);
    }

    public boolean esisteManutentore(String username) {
        return manutentoreRepository.existsByUsername(username);
    }

    public Iterable<Manutentore> getAllManutentori() {
        return manutentoreRepository.findAll();
    }

    public void deleteManutentore(Long id) {
        if (!manutentoreRepository.existsById(id)) {
            throw new RuntimeException("Manutentore non trovato");
        }
        manutentoreRepository.deleteById(id);
    }

    public void updatePassword(Long id, String nuovaPassword) {
        Optional<Manutentore> manutentoreOpt = manutentoreRepository.findById(id);

        if (manutentoreOpt.isEmpty()) {
            throw new RuntimeException("Manutentore non trovato");
        }

        Manutentore manutentore = manutentoreOpt.get();
        manutentore.setPassword(nuovaPassword);
        manutentoreRepository.save(manutentore);
    }
}

