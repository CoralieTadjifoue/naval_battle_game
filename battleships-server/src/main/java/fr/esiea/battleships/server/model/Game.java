package fr.esiea.battleships.server.model;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private String gameId;
    private Board board;
    private List<Ship> ships;
    private boolean isGameOver;

    public Game(String gameId) {
        this.gameId = gameId;
        this.board = new Board();
        this.ships = initializeShips();
        this.isGameOver = false;
    }

    private List<Ship> initializeShips() {
        List<Ship> ships = new ArrayList<>();
        ships.add(new Ship("Aircraft Carrier", 4));
        ships.add(new Ship("Cruiser", 3));
        ships.add(new Ship("Destroyer", 2));
        ships.add(new Ship("Torpedo Boat", 1));
        return ships;
    }

    public String fireAtTarget(String target) {
        int row = target.charAt(0) - 'A'; // Convert letter to row index (0-9)
        int col = Integer.parseInt(target.substring(1)) - 1; // Convert number to column index (0-9)

        Cell cell = board.getCell(row, col);
        if (cell.isHit()) {
            return "miss";
        }

        cell.setHit(true);

        for (Ship ship : ships) {
            if (ship.isAtPosition(row, col)) {
                ship.hit();
                if (ship.isSunk()) {
                    return "sunk";
                }
                return "hit";
            }
        }

        return "miss";
    }

    public boolean areShipsLeft() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
    }

    // Getters and Setters
    public String getGameId() {
        return gameId;
    }
    public Board getBoard() {
        return board;
    }
    public List<Ship> getShips() {
        return ships;
    }
    public boolean isGameOver() {
        return isGameOver;
    }
    public void setGameOver(boolean gameOver) {
        isGameOver = gameOver;
    }

}