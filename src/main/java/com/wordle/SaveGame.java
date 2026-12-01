package com.wordle;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.wordle.Gamemodes.AbstractGame;
import com.wordle.Gamemodes.HardGame;
import com.wordle.Gamemodes.MediumGame;
import com.wordle.Gamemodes.StandardGame;


/**
 * Represents a saved game session, storing its configuration,
 * time, game instance, guess history, and completion state.
 * Implements Serializable so game sessions can be saved.
 */
public class SaveGame implements Serializable {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    private final String id;
    private final String gameMode;
    private final String language;
    private final int wordLength;
    private final int maxGuesses;
    private final LocalDateTime createdAt;
    private LocalDateTime lastSavedAt;

    private final AbstractGame game;
    private final List<String> guesses = new ArrayList<>();
    private boolean finished = false;
    private boolean won = false;

    /**
     * Creates a new SaveGame with a unique ID, current time, and a new
     * game instance matching the specified configuration.
     *
     * @param gameMode   the name of the selected game mode
     * @param language   the language of the word list
     * @param wordLength the length of the target word
     * @param maxGuesses the maximum number of guesses allowed
     */
    public SaveGame(String gameMode, String language, int wordLength, int maxGuesses) {
        this.id = UUID.randomUUID().toString();
        this.gameMode = gameMode;
        this.language = language;
        this.wordLength = wordLength;
        this.maxGuesses = maxGuesses;
        this.createdAt = LocalDateTime.now();
        this.lastSavedAt = this.createdAt;
        this.game = switch (gameMode) {
            case "Medium" -> new MediumGame(language, wordLength);
            case "Hard" -> new HardGame(language, wordLength);
            default -> new StandardGame(language, wordLength);
        };
    }

    /**
     * Records a guessed word in uppercase and updates the last-saved timestamp.
     *
     * @param guess the word guessed by the player
     */
    public void addGuess(String guess) {
        guesses.add(guess.toUpperCase());
        updateLastSaved();
    }

    
    /**
     * Updates the last-saved timestamp to the current date and time.
     */
    public void updateLastSaved() {
        this.lastSavedAt = LocalDateTime.now();
    }

    /**
     * Returns a formatted title for displaying this save, combining the
     * creation date and game mode.
    *
     * @return the formatted display title
     */
    public String getDisplayTitle() {
        return createdAt.format(DATE_FORMATTER) + "  •  " + gameMode;
    }

    /**
     * Returns a formatted summary of the game's language, word length,
     * and guess progress.
     *
     * @return the formatted configuration summary
     */
    public String getConfigSummary() {
        return String.format("%s  •  %d Letters  •  %d/%d Guesses",
            language, wordLength, guesses.size(), maxGuesses);
    }

    /**
     * Updates the completion and win state of this game.
     *
     * @param finished true if the game has ended
     * @param won      true if the player won the game
     */
    public void setFinished(boolean finished, boolean won) {
        this.finished = finished;
        this.won = won;
    }
    
    /**
     * Returns the unique identifier of this save.
     *
     * @return the save ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of the game mode for this save.
     *
     * @return the game mode name
     */
    public String getGameMode() {
        return gameMode;
    }

    /**
     * Returns the language used in this game.
     *
     * @return the game language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Returns the required word length for this game.
     *
     * @return the word length
     */
    public int getWordLength() {
        return wordLength;
    }

    /**
     * Returns the maximum number of guesses allowed in this game.
     *
     * @return the maximum guess count
     */
    public int getMaxGuesses() {
        return maxGuesses;
    }

    /**
     * Returns the date and time when this game was created.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the date and time when this game was last updated or saved.
     *
     * @return the last-saved timestamp
     */
    public LocalDateTime getLastSaved() {
        return lastSavedAt;
    }

    /**
     * Returns the underlying game instance associated with this save.
     *
     * @return the AbstractGame instance
     */
    public AbstractGame getGame() {
        return game;
    }

    /**
     * Returns the list of guesses made so far, in uppercase.
     *
     * @return the list of guessed words
     */
    public List<String> getGuesses() {
        return guesses;
    }

    /**
     * Returns whether this game has ended.
     *
     * @return true if the game is finished, false otherwise
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Returns whether the player won this game.
     *
     * @return true if the game was won, false otherwise
     */
    public boolean isWon() {
        return won;
    }

}
