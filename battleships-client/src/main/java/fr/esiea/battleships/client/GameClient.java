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

import java.util.HashSet;
import java.util.Set;

@Component
public class GameClient {
    private static final Logger logger = LoggerFactory.getLogger(GameClient.class);
    private static final String SERVER_URL = "http://localhost:9090/api";

    private final RestTemplate restTemplate;
    private final Set<String> firedTargets = new HashSet<>(); // Track fired targets
    private String lastHit = null;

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
                firedTargets.add(target);
                logger.info("Fired at {}: {}", target, fireResponse.getMessage());


                if (fireResponse.getResult().getConsequence().equals(FireResponseResult.ConsequenceEnum.HIT) ||
                        fireResponse.getResult().getConsequence().equals(FireResponseResult.ConsequenceEnum.SUNK)) {
                    lastHit = target;
                }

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
        if (lastHit != null) {
            String target = getAdjacentTarget(lastHit);
            if (target != null) {
                return target;
            }
        }

        return getGridBasedTarget();
    }


    private String getAdjacentTarget(String lastHit) {
        char row = lastHit.charAt(0);
        int col = Integer.parseInt(lastHit.substring(1));

        String[] directions = {
                "" + (char) (row - 1) + col,
                "" + (char) (row + 1) + col,
                "" + row + (col - 1),
                "" + row + (col + 1)
        };

        for (String target : directions) {
            if (isValidTarget(target) && !firedTargets.contains(target)) {
                return target;
            }
        }


        lastHit = null;
        return null;
    }


    private String getGridBasedTarget() {
        for (char row = 'A'; row <= 'J'; row++) {
            for (int col = 1; col <= 10; col++) {
                String target = "" + row + col;
                if (!firedTargets.contains(target) && (row + col) % 2 == 0) {
                    return target;
                }
            }
        }

        return getRandomTarget();
    }


    private String getRandomTarget() {
        char row;
        int col;
        String target;

        do {
            row = (char) ('A' + (int) (Math.random() * 10));
            col = (int) (Math.random() * 10) + 1;
            target = "" + row + col;
        } while (firedTargets.contains(target)); // if the target hasnt been hit before

        return target;
    }


    private boolean isValidTarget(String target) {
        if (target.length() < 2) {
            return false;
        }

        char row = target.charAt(0);
        int col;

        try {
            col = Integer.parseInt(target.substring(1));
        } catch (NumberFormatException e) {
            return false;
        }

        return row >= 'A' && row <= 'J' && col >= 1 && col <= 10;
    }
}