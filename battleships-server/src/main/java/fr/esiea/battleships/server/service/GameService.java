package fr.esiea.battleships.server.service;

import fr.esiea.battleships.server.model.CreateGameResponse;
import fr.esiea.battleships.server.model.FireResponse;
import fr.esiea.battleships.server.model.FireResponseResult;
import fr.esiea.battleships.server.model.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class GameService {

    private final Map<String, Game> games = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    public CreateGameResponse createGame(String clientName, int gameNumber) {
        String gameId = clientName + "-" + gameNumber;
        Game game = new Game(gameId);
        games.put(gameId, game);

        logger.info("New game created with ID: {}", gameId);

        CreateGameResponse response = new CreateGameResponse();
        response.setGameId(gameId);
        response.setMessage("Game created successfully");
        return response;
    }

    public FireResponse fireAtTarget(String gameId, String target) {
        Game game = games.get(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        String consequence = game.fireAtTarget(target);
        boolean shipLeft = game.areShipsLeft();

        logger.info("Fired at {}: consequence={}, shipLeft={}", target, consequence, shipLeft);

        FireResponseResult result = new FireResponseResult();
        result.setConsequence(FireResponseResult.ConsequenceEnum.valueOf(consequence));
        result.setShipLeft(shipLeft);

        FireResponse response = new FireResponse();
        response.setMessage("Fired at " + target);
        response.setResult(result);
        return response;
    }

    public void stopGame(String gameId) {
        games.remove(gameId);
    }
}