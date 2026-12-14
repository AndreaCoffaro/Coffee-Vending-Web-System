package eu.powercoffy.progettows.repository;

import eu.powercoffy.progettows.domain.Cliente;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*Repository per l'entità Cliente*/
@Repository
public interface ClienteRepository extends CrudRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Cliente> findByDistributoreConnesso(String distributoreConnesso);
}