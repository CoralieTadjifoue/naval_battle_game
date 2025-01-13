package fr.esiea.battleships.server.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Board {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "board")
    private List<Cell> grid;

    @OneToOne(mappedBy = "board")
    private Game game;

    public Board() {
        this.grid = new ArrayList<>();
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                Cell cell = new Cell(i, j);
                cell.setBoard(this); // Set the board reference for each cell
                grid.add(cell);
            }
        }
    }

    public Cell getCell(int row, int col) {
        return grid.stream()
                .filter(cell -> cell.getRow() == row && cell.getColumn() == col)
                .findFirst()
                .orElse(null);
    }

    public boolean isCellOccupied(int row, int col) {
        Cell cell = getCell(row, col);
        return cell != null && cell.getShip() != null;
    }

    public List<Cell> getGrid() {
        return grid;
    }

    public void setGrid(List<Cell> grid) {
        this.grid = grid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}