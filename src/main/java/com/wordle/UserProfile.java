package com.wordle;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player's profile, storing game statistics and saved games.
 * Implements Serializable so profiles can be saved.
 */
public class UserProfile implements Serializable {
    private int gamesPlayed = 0;
    private int gamesWon = 0;
    private final List<SaveGame> saves = new ArrayList<>();

    /**
     * Increments the total number of games played by one.
     */
    public void incrementGamesPlayed() {
        gamesPlayed++;
    }

    /**
     * Increments the total number of games won by one.
     */
    public void incrementGamesWon() {
        gamesWon++;
    }

    /**
     * Adds a saved game to the save list. 
     * If a save with the same ID already exists, it is placed to the front.
     *
     * @param save the SaveGame to add or update
     */
    public void addOrUpdateSave(SaveGame save) {
        saves.removeIf(s -> s.getId().equals(save.getId()));
        saves.add(0, save);
    }

    /**
     * Removes the saved game with the specified ID from the profile, if present.
     *
     * @param id the id of the save to remove
     */
    public void removeSave(String id) {
        saves.removeIf(s -> s.getId().equals(id));
    }

    /**
     * Returns the total number of games played by this user.
     *
     * @return the number of games played
     */
    public int getGamesPlayed() {
        return gamesPlayed;
    }

    /**
     * Returns the total number of games won by this user.
     *
     * @return the number of games won
     */
    public int getGamesWon() {
        return gamesWon;
    }

    /**
     * Returns the list of saved games
     *
     * @return the list of SaveGame instances
     */
    public List<SaveGame> getSaves() {
        return saves;
    }

}
