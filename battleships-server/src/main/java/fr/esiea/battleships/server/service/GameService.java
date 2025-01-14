package fr.esiea.battleships.server.service;

import fr.esiea.battleships.server.model.CreateGameResponse;
import fr.esiea.battleships.server.model.FireResponse;
import fr.esiea.battleships.server.model.FireResponseResult;
import fr.esiea.battleships.server.model.Game;
import fr.esiea.battleships.server.model.Ship;
import fr.esiea.battleships.server.repository.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;


import java.util.List;

@Service
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    @Autowired
    private GameRepository gameRepository;

    public CreateGameResponse createGame(String clientName, int gameNumber) {
        String gameId = clientName + "-" + gameNumber;
        Game game = new Game(gameId, clientName);

        List<Ship> ships = game.getShips();
        for (Ship ship : ships) {
            ship.setGame(game);
        }

        game.placeShips();
        gameRepository.save(game);

        logger.info("New game created with ID: {}", gameId);
        logger.info("Game saved to database: {}", gameRepository.findById(gameId).isPresent());

        MDC.clear();

        CreateGameResponse response = new CreateGameResponse();
        response.setGameId(gameId);
        response.setMessage("Game created successfully");
        return response;
    }

    public FireResponse fireAtTarget(String gameId, String target) {
        logger.info("Attempting to fire at target in game with ID: {}", gameId);

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> {
                    logger.error("Game not found with ID: {}", gameId);
                    return new IllegalArgumentException("Game not found");
                });

        logger.info("Game found: {}", game);

        String consequence = game.fireAtTarget(target);
        boolean shipLeft = game.areShipsLeft();
        int sunkCount = (int) game.getShips().stream().filter(Ship::isSunk).count();

        gameRepository.save(game);

        logger.info("Fired at {}: consequence={}, shipLeft={}, sunkCount={}", target, consequence, shipLeft, sunkCount);

        FireResponseResult result = new FireResponseResult();


        FireResponseResult.ConsequenceEnum consequenceEnum;
        switch (consequence) {
            case "miss":
                consequenceEnum = FireResponseResult.ConsequenceEnum.MISS;
                break;
            case "hit":
                consequenceEnum = FireResponseResult.ConsequenceEnum.HIT;
                break;
            case "sunk":
                consequenceEnum = FireResponseResult.ConsequenceEnum.SUNK;
                break;
            default:
                throw new IllegalArgumentException("Invalid consequence: " + consequence);
        }

        result.setConsequence(consequenceEnum);
        result.setShipLeft(shipLeft);


        FireResponse response = new FireResponse();
        response.setMessage("Fired at " + target + "|sunkCount:" + sunkCount);
        response.setResult(result);
        return response;
    }

    public void stopGame(String gameId) {
        gameRepository.deleteById(gameId);
        logger.info("Game stopped and removed from database: {}", gameId);
    }

    public Game getGameById(String gameId) {
        return gameRepository.findById(gameId).orElse(null);
    }
}