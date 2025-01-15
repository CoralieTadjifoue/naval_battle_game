package fr.esiea.battleships.server.controller;

import fr.esiea.battleships.server.model.CreateGameRequest;
import fr.esiea.battleships.server.model.CreateGameResponse;
import fr.esiea.battleships.server.model.FireRequest;
import fr.esiea.battleships.server.model.FireResponse;
import fr.esiea.battleships.server.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class GameControllerTest {

    @InjectMocks
    private GameController gameController;

    @Mock
    private GameService gameService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateGame() {
        CreateGameRequest request = new CreateGameRequest();
        request.setClientName("Player1");
        request.setGameNumber(1);

        CreateGameResponse response = new CreateGameResponse();
        response.setGameId("Player1-1");
        response.setMessage("Game created successfully");

        when(gameService.createGame(any(String.class), any(Integer.class))).thenReturn(response);

        ResponseEntity<CreateGameResponse> result = gameController.createGame(request);

        assertEquals(201, result.getStatusCodeValue());
        assertEquals("Player1-1", result.getBody().getGameId());
        assertEquals("Game created successfully", result.getBody().getMessage());
    }

    @Test
    public void testFireAtTarget() {
        FireRequest request = new FireRequest();
        request.setTarget("A1");

        FireResponse response = new FireResponse();
        response.setMessage("Fired at A1|sunkCount:0");

        when(gameService.fireAtTarget(any(String.class), any(String.class))).thenReturn(response);

        ResponseEntity<?> result = gameController.fireAtTarget("Player1-1", request);

        assertEquals(200, result.getStatusCodeValue());
        assertEquals("Fired at A1|sunkCount:0", ((FireResponse) result.getBody()).getMessage());
    }

    @Test
    public void testStopGame() {
        ResponseEntity<Void> result = gameController.stopGame("Player1-1");

        assertEquals(204, result.getStatusCodeValue());
    }
}