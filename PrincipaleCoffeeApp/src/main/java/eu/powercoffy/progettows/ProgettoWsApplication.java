package eu.powercoffy.progettows;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//Avvia Tutti i componenti/bean necessari per l'applicazione
@SpringBootApplication //Include @Configuration, @EnableAutoConfiguration e @ComponentScan
public class ProgettoWsApplication {

    public static void main(String[] args) {

        SpringApplication.run(ProgettoWsApplication.class, args);
    }

}
