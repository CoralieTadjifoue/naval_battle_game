package fr.esiea.battleships.client;

import fr.esiea.battleships.client.model.CreateGameRequest;
import fr.esiea.battleships.client.model.CreateGameResponse;
import fr.esiea.battleships.client.model.FireRequest;
import fr.esiea.battleships.client.model.FireResponse;
import fr.esiea.battleships.client.model.FireResponseResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GameClientTest {

    private RestTemplate restTemplate;
    private GameClient gameClient;

    @BeforeEach
    public void setUp() {
        restTemplate = mock(RestTemplate.class);

        gameClient = new GameClient(restTemplate);
    }

    @Test
    public void testPlayGame() {
        CreateGameResponse createGameResponse = new CreateGameResponse();
        createGameResponse.setGameId("Player1-1");
        when(restTemplate.postForObject(anyString(), any(CreateGameRequest.class), eq(CreateGameResponse.class)))
                .thenReturn(createGameResponse);

        FireResponse fireResponse = new FireResponse();
        FireResponseResult result = new FireResponseResult();
        result.setConsequence(FireResponseResult.ConsequenceEnum.SUNK);
        result.setShipLeft(false);
        fireResponse.setResult(result);
        fireResponse.setMessage("Fired at A1|sunkCount:0");

        when(restTemplate.exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(FireResponse.class)))
                .thenReturn(ResponseEntity.ok(fireResponse));

        gameClient.playGame("Player1", 1);

        verify(restTemplate, times(1)).postForObject(anyString(), any(CreateGameRequest.class), eq(CreateGameResponse.class));
        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(FireResponse.class));
    }

    @Test
    public void testGenerateTarget() {
        String target = gameClient.generateTarget();
        assertNotNull(target);
        assertTrue(target.matches("[A-J]\\d{1,2}"));
    }


    @Test
    public void testGetGridBasedTarget() {
        String target = gameClient.getGridBasedTarget();
        assertNotNull(target);
        assertTrue(target.matches("[A-J]\\d{1,2}"));
    }

    @Test
    public void testGetRandomTarget() {
        String target = gameClient.getRandomTarget();
        assertNotNull(target);
        assertTrue(target.matches("[A-J]\\d{1,2}"));
    }

    @Test
    public void testIsValidTarget() {
        assertTrue(gameClient.isValidTarget("A1"));
        assertTrue(gameClient.isValidTarget("J10"));
        assertFalse(gameClient.isValidTarget("K1")); // Invalid row
        assertFalse(gameClient.isValidTarget("A11")); // Invalid column
        assertFalse(gameClient.isValidTarget("AA1")); // Invalid format
        assertFalse(gameClient.isValidTarget("A")); // Invalid format
    }
}