package fr.esiea.battleships.server.model;

public class Board {
    private Cell[][] grid;

    public Board() {
        grid = new Cell[10][10];
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
    }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public boolean isCellOccupied(int row, int col) {
        return grid[row][col].getShip() != null;
    }


    public Cell[][] getGrid() {
        return grid;
    }
    public void setGrid(Cell[][] grid) {
        this.grid = grid;
    }

}