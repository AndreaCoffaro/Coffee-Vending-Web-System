package eu.powercoffy.progettows.service;

import eu.powercoffy.progettows.domain.Cliente;
import eu.powercoffy.progettows.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public Cliente registra(String nome, String cognome, String email, String password) {
        if (clienteRepository.existsByEmail(email)) {
            throw new RuntimeException("Email già registrata");
        }

        Cliente cliente = new Cliente(nome, cognome, email, password);
        cliente.setCredito(0.0);

        return clienteRepository.save(cliente);
    }


    public Optional<Cliente> getClienteByEmail(String email) {
        return clienteRepository.findByEmail(email);
    }

    public Cliente connetti(String email, String codiceDistributore) {
        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cliente non trovato"));

        Optional<Cliente> clienteConnessoAlDistributore = clienteRepository.findByDistributoreConnesso(codiceDistributore);

        if (clienteConnessoAlDistributore.isPresent()) {
            Cliente altroCliente = clienteConnessoAlDistributore.get();

            if (!altroCliente.getEmail().equals(email) && altroCliente.getConnesso()) {
                throw new RuntimeException("Distributore già occupato da un altro cliente: " + altroCliente.getNomeCompleto());
            }
        }

        cliente.setDistributoreConnesso(codiceDistributore);
        cliente.setConnesso(true);

        return clienteRepository.save(cliente);
    }

    public Cliente disconnetti(String email) {
        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cliente non trovato"));

        cliente.setDistributoreConnesso(null);
        cliente.setConnesso(false);

        return clienteRepository.save(cliente);
    }

    public Cliente ricaricaCredito(String email, Double importo) {
        if (importo == null || importo <= 0) {
            throw new RuntimeException("Importo non valido");
        }

        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cliente non trovato"));

        Double nuovoCredito = cliente.getCredito() + importo;
        cliente.setCredito(nuovoCredito);
        cliente.setUltimaRicarica(LocalDateTime.now());

        return clienteRepository.save(cliente);
    }

    public Cliente scalaCredito(String email, Double importo) {
        if (importo == null || importo <= 0) {
            throw new RuntimeException("Importo non valido");
        }

        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cliente non trovato"));

        if (cliente.getCredito() < importo) {
            throw new RuntimeException("Credito insufficiente");
        }

        Double nuovoCredito = cliente.getCredito() - importo;
        cliente.setCredito(nuovoCredito);

        return clienteRepository.save(cliente);
    }

    public boolean esisteCliente(String email) {
        return clienteRepository.existsByEmail(email);
    }
}