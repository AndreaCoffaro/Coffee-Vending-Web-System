package eu.powercoffy.progettows.repository;

import eu.powercoffy.progettows.domain.Manutentore;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*Repository per l'entità Manutentore*/
@Repository
public interface ManutentoreRepository extends CrudRepository<Manutentore, Long> {

    Optional<Manutentore> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}

