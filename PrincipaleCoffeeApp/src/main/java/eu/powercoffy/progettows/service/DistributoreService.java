package eu.powercoffy.progettows.service;

import eu.powercoffy.progettows.domain.Distributore;
import eu.powercoffy.progettows.domain.Guasto;
import eu.powercoffy.progettows.repository.DistributoreRepository;
import eu.powercoffy.progettows.repository.GuastoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

/*Service per gestire i distributori - Solo database_principale */
@Service
@Transactional
public class DistributoreService {

    @Autowired
    private DistributoreRepository distributoreRepository;

    @Autowired
    private GuastoRepository guastoRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${monitoraggio.base.url}")
    private String monitoraggioBaseUrl;

    /*Crea un nuovo distributore nel database_principale*/
    public Distributore createDistributore(String codiceDistributore, String modello, String ubicazione) {
        Distributore distributore = new Distributore(codiceDistributore, modello, ubicazione);
        return distributoreRepository.save(distributore);
    }

    /*Ottieni un distributore dal database_principale*/
    public Distributore getDistributore(String codiceDistributore) {
        Distributore distributore = distributoreRepository.findByCodiceDistributore(codiceDistributore).orElse(null);

        if (distributore != null) {
            List<Guasto> guasti = (List<Guasto>) guastoRepository.findAllByCodiceDistributoreAndRisoltoFalse(codiceDistributore);
            distributore.setGuasti(guasti);
        }

        return distributore;
    }

    /*Ottieni tutti i distributori dal database_principale*/
    public List<Distributore> getAllDistributori() {
        List<Distributore> distributori = (List<Distributore>) distributoreRepository.findAll();

        for (Distributore dist : distributori) {
            List<Guasto> guasti = (List<Guasto>) guastoRepository.findAllByCodiceDistributoreAndRisoltoFalse(dist.getCodiceDistributore());
            dist.setGuasti(guasti);
        }

        return distributori;
    }

    /*Ottieni i guasti di un distributore*/
    public List<Guasto> getGuastiDistributore(String codiceDistributore) {
        return (List<Guasto>) guastoRepository.findAllByCodiceDistributoreAndRisoltoFalse(codiceDistributore);
    }


    /*Elimina un distributore*/
    public void deleteDistributore(String codiceDistributore) {
        distributoreRepository.deleteByCodiceDistributore(codiceDistributore);
    }

    /*Verifica se esiste un distributore*/
    public boolean existsDistributore(String codiceDistributore) {
        return distributoreRepository.existsByCodiceDistributore(codiceDistributore);
    }

    /*Ripristina le forniture di un distributore al 100%*/
    public void ripristinaForniture(String codiceDistributore) {
        Distributore distributore = distributoreRepository.findByCodiceDistributore(codiceDistributore)
                .orElseThrow(() -> new RuntimeException("Distributore non trovato: " + codiceDistributore));

        distributore.setLivelloCaffe(100);
        distributore.setLivelloLatte(100);
        distributore.setLivelloCioccolato(100);
        distributore.setLivelloZucchero(100);
        distributore.setLivelloBicchieri(100);
        distributore.setLivelloAcqua(100);

        distributoreRepository.save(distributore);
    }

    /*Risolvi tutti i guasti di un distributore*/
    public int risolviGuasti(String codiceDistributore) {
        Collection<Guasto> guastiNonRisolti = guastoRepository.findAllByCodiceDistributoreAndRisoltoFalse(codiceDistributore);

        int count = 0;
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        for (Guasto guasto : guastiNonRisolti) {
            guasto.setRisolto(true);
            guasto.setDataRisoluzione(now);
            guastoRepository.save(guasto);
            count++;
        }

        return count;
    }

    /*Cambia lo stato di un distributore nel servizio di monitoraggio */
    public boolean cambiaStatoMonitoraggio(String codiceDistributore, String nuovoStato) {
        HttpURLConnection conn = null;
        try {
            String urlString = monitoraggioBaseUrl + "/api/gestione-distributore";
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            String body = "azione=cambiaStato&codiceDistributore=" + codiceDistributore + "&nuovoStato=" + nuovoStato;

            conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            conn.getOutputStream().flush();
            conn.getOutputStream().close();

            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                String xmlResponse = response.toString();
                return xmlResponse.contains("<success>true</success>");
            }

            return false;

        } catch (Exception e) {
            System.err.println("Errore cambiaStato: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /*Verifica se un distributore è ATTIVO nel servizio di monitoraggio*/
    /* Utilizzo questo metodo per non far connettere il cliente se il distributore non è attivo */
    public boolean isDistributoreAttivo(String codiceDistributore) {
        try {
            String url = monitoraggioBaseUrl + "/api/mappa-distributori";

            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return false;
            }

            return response.getBody().stream()
                .filter(dist -> codiceDistributore.equals(dist.get("codiceDistributore")))
                .findFirst()
                .map(dist -> "ATTIVO".equals(dist.get("stato")))
                .orElse(false);

        } catch (Exception e) {
            return false;
        }
    }
}


