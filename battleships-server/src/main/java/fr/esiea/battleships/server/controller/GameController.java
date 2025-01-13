package fr.esiea.battleships.server.controller;

import fr.esiea.battleships.server.model.*;
import fr.esiea.battleships.server.service.GameService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:63342")
@RestController
@RequestMapping("/api/games")
public class GameController {

    @Autowired
    private GameService gameService;

    private static final Logger logger = LoggerFactory.getLogger(GameController.class);

    @PostMapping
    public ResponseEntity<CreateGameResponse> createGame(@RequestBody CreateGameRequest request) {
        CreateGameResponse response = gameService.createGame(request.getClientName(), request.getGameNumber());
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/{gameId}")
    public ResponseEntity<?> fireAtTarget(@PathVariable String gameId, @RequestBody FireRequest request) {
        try {
            logger.info("Firing at target in game with ID: {}", gameId);
            FireResponse response = gameService.fireAtTarget(gameId, request.getTarget());
            logger.info("Fire response: {}", response);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Game not found with ID: {}", gameId, e);
            return ResponseEntity.status(404).body(new ErrorResponse());
        }
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> stopGame(@PathVariable String gameId) {
        gameService.stopGame(gameId);
        return ResponseEntity.noContent().build();
    }
}