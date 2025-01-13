package fr.esiea.battleships.server.controller;

import fr.esiea.battleships.server.model.CreateGameRequest;
import fr.esiea.battleships.server.model.CreateGameResponse;
import fr.esiea.battleships.server.model.FireRequest;
import fr.esiea.battleships.server.model.FireResponse;
import fr.esiea.battleships.server.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/games")
public class GameController {

    @Autowired
    private GameService gameService;

    @PostMapping
    public ResponseEntity<CreateGameResponse> createGame(@RequestBody CreateGameRequest request) {
        CreateGameResponse response = gameService.createGame(request.getClientName(), request.getGameNumber());
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/{gameId}")
    public ResponseEntity<FireResponse> fireAtTarget(@PathVariable String gameId, @RequestBody FireRequest request) {
        FireResponse response = gameService.fireAtTarget(gameId, request.getTarget());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> stopGame(@PathVariable String gameId) {
        gameService.stopGame(gameId);
        return ResponseEntity.noContent().build();
    }
}