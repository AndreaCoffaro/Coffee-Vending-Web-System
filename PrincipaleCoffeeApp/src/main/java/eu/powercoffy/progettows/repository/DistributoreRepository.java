package eu.powercoffy.progettows.repository;

import eu.powercoffy.progettows.domain.Distributore;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*Repository Spring Data per l'entità Distributore*/
@Repository
public interface DistributoreRepository extends CrudRepository<Distributore, Long> {

    Optional<Distributore> findByCodiceDistributore(String codiceDistributore);


    void deleteByCodiceDistributore(String codiceDistributore);

    boolean existsByCodiceDistributore(String codiceDistributore);
}

