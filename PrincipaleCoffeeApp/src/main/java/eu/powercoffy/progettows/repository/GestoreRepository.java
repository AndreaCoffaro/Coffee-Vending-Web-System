package eu.powercoffy.progettows.repository;

import eu.powercoffy.progettows.domain.Gestore;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*Repository per l'entità Gestore*/
@Repository
public interface GestoreRepository extends CrudRepository<Gestore, Long> {

    Optional<Gestore> findByUsername(String username);

    boolean existsByUsername(String username);
}

