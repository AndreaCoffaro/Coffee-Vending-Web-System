package eu.powercoffy.progettows.repository;

import eu.powercoffy.progettows.domain.Guasto;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/*Repository Spring Data per l'entità Guasto*/
@Repository
public interface GuastoRepository extends CrudRepository<Guasto, Long> {

    Collection<Guasto> findAllByCodiceDistributoreAndRisoltoFalse(String codiceDistributore);


}

