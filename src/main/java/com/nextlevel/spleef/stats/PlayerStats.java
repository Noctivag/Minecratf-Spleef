package com.nextlevel.spleef.stats;

import java.util.UUID;

public class PlayerStats {

    private final UUID uuid;
    private int wins;
    private int losses;
    private int gamesPlayed;

    public PlayerStats(UUID uuid) {
        this.uuid = uuid;
        this.wins = 0;
        this.losses = 0;
        this.gamesPlayed = 0;
    }

    public PlayerStats(UUID uuid, int wins, int losses, int gamesPlayed) {
        this.uuid = uuid;
        this.wins = wins;
        this.losses = losses;
        this.gamesPlayed = gamesPlayed;
    }

    public void incrementWins() {
        this.wins++;
    }

    public void incrementLosses() {
        this.losses++;
    }

    public void incrementGamesPlayed() {
        this.gamesPlayed++;
    }

    public double getWinRate() {
        if (gamesPlayed == 0) return 0.0;
        return (double) wins / gamesPlayed * 100.0;
    }

    // Getters
    public UUID getUuid() {
        return uuid;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    // Setters
    public void setWins(int wins) {
        this.wins = wins;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }
}
