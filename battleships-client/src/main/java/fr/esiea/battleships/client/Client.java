package fr.esiea.battleships.client;

import fr.esiea.battleships.util.LogDirectoryCreator;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.slf4j.MDC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class Client {

    public static void main(String[] args) {
        String clientName = "Player1";
        int gameNumber = 1;
        String gameId = clientName + "-" + gameNumber;

        MDC.put("clientname", clientName);
        MDC.put("gameId", gameId);


        ConfigurableApplicationContext context = SpringApplication.run(Client.class, args);


        GameClient gameClient = context.getBean(GameClient.class);
        gameClient.playGame(clientName, gameNumber);
        LogDirectoryCreator.createLogDirectory();


        MDC.clear();
    }

    @Bean
    public RestTemplate restTemplate() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(HttpClients.createDefault());
        return new RestTemplate(factory);
    }
}