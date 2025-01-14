package fr.esiea.battleships.server.model;

public class Score {
    private String gameId;
    private String playerName;
    private int score;
    private int misses;
    private int hits;
    private int sunkShips;


    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getMisses() {
        return misses;
    }

    public void setMisses(int misses) {
        this.misses = misses;
    }

    public int getHits() {
        return hits;
    }

    public void setHits(int hits) {
        this.hits = hits;
    }

    public int getSunkShips() {
        return sunkShips;
    }

    public void setSunkShips(int sunkShips) {
        this.sunkShips = sunkShips;
    }
}