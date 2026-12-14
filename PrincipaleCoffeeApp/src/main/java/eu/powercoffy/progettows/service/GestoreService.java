package eu.powercoffy.progettows.service;

import eu.powercoffy.progettows.domain.Gestore;
import eu.powercoffy.progettows.repository.GestoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/*Service per gestire la logica di business dei gestori*/
@Service
@Transactional
public class GestoreService {

    @Autowired
    private GestoreRepository gestoreRepository;

    public Optional<Gestore> getGestoreByUsername(String username) {
        return gestoreRepository.findByUsername(username);
    }

}

