package fr.esiea.battleships.server.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
public class Ship {
    private static final Logger logger = LoggerFactory.getLogger(Ship.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private int size;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "ship")
    private List<Cell> positions;

    private boolean isSunk;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

    public Ship() {
        this.positions = new ArrayList<>();
    }

    public Ship(String type, int size, Game game) {
        this();
        this.type = type;
        this.size = size;
        this.game = game;
    }

    public void placeShip(int startRow, int startCol, boolean isVertical, Board board) {
        logger.info("Placing ship {} at ({}, {})", type, startRow, startCol);

        for (int i = 0; i < size; i++) {
            int row = isVertical ? startRow + i : startRow;
            int col = isVertical ? startCol : startCol + i;
            Cell cell = board.getCell(row, col);
            cell.setShip(this);
            positions.add(cell);

            logger.info("Ship {} placed at ({}, {})", type, row, col);
        }
    }

    public boolean isAtPosition(int row, int col) {
        return positions.stream().anyMatch(cell -> cell.getRow() == row && cell.getColumn() == col);
    }

    public void hit() {
        isSunk = positions.stream().allMatch(Cell::isHit);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<Cell> getPositions() {
        return positions;
    }

    public void setPositions(List<Cell> positions) {
        this.positions = positions;
    }

    public boolean isSunk() {
        return isSunk;
    }

    public void setSunk(boolean sunk) {
        isSunk = sunk;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}