package fr.esiea.battleships.client;

import fr.esiea.battleships.client.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Component
public class GameClient {
    private static final Logger logger = LoggerFactory.getLogger(GameClient.class);
    private static final String SERVER_URL = "http://localhost:9090/api";

    private final RestTemplate restTemplate;

    public GameClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void playGame(String clientName, int gameNumber) {
        CreateGameRequest createGameRequest = new CreateGameRequest();
        createGameRequest.setClientName(clientName);
        createGameRequest.setGameNumber(gameNumber);

        CreateGameResponse createGameResponse = restTemplate.postForObject(
                SERVER_URL + "/games",
                createGameRequest,
                CreateGameResponse.class
        );

        String gameId = createGameResponse.getGameId();
        logger.info("Game created with ID: {}", gameId);

        int shotsFired = 0;
        boolean gameRunning = true;

        while (gameRunning) {
            try {
                String target = generateTarget();
                FireRequest fireRequest = new FireRequest();
                fireRequest.setTarget(target);


                ResponseEntity<FireResponse> response = restTemplate.exchange(
                        SERVER_URL + "/games/" + gameId,
                        HttpMethod.PUT,
                        new HttpEntity<>(fireRequest),
                        FireResponse.class
                );

                FireResponse fireResponse = response.getBody();
                shotsFired++;
                logger.info("Server response: {}", fireResponse.getMessage());

                // Check if all ships are sunk
                if (fireResponse.getResult().getConsequence().equals(FireResponseResult.ConsequenceEnum.SUNK) &&
                        !fireResponse.getResult().getShipLeft()) {
                    logger.info("All ships sunk! Stopping the game.");
                    gameRunning = false;
                }
            } catch (ResourceAccessException e) {
                logger.error("Server is unreachable. Stopping the game.");
                gameRunning = false;
            } catch (Exception e) {
                logger.error("An error occurred: {}", e.getMessage());
                gameRunning = false;
            }
        }


        try {
            restTemplate.delete(SERVER_URL + "/games/" + gameId);
            logger.info("Game stopped. Total shots fired: {}", shotsFired);
        } catch (Exception e) {
            logger.error("Failed to stop the game: {}", e.getMessage());
        }
    }

    private String generateTarget() {
        char row = (char) ('A' + (int) (Math.random() * 10));  // Random row (A-J)
        int col = (int) (Math.random() * 10) + 1;  // Random column (1-10)
        return "" + row + col;
    }
}