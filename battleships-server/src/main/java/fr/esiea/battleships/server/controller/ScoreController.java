package fr.esiea.battleships.server.controller;

import fr.esiea.battleships.server.model.Game;
import fr.esiea.battleships.server.model.Score;
import fr.esiea.battleships.server.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class ScoreController {

    @Autowired
    private GameService gameService;

    @GetMapping("/{gameId}/score")
    public ResponseEntity<Score> getScore(@PathVariable String gameId) {
        Game game = gameService.getGameById(gameId);
        if (game == null) {
            return ResponseEntity.notFound().build();
        }

        Score score = game.getScore(game.getPlayerName());
        return ResponseEntity.ok(score);
    }
}