package com.wordle;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.wordle.Gamemodes.AbstractGame;
import com.wordle.Gamemodes.StandardGame;

public class SaveGame implements Serializable {
    private static final long serialVersionUID = 3L;
    private static final DateTimeFormatter TITLE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    private final String id;
    private final String gameMode;
    private final String language;
    private final int wordLength;
    private final int maxGuesses;
    private final LocalDateTime createdAt;
    private LocalDateTime lastSaved;

    private final AbstractGame game;
    private final List<String> guesses = new ArrayList<>();
    private boolean finished = false;
    private boolean won = false;

    public SaveGame(String gameMode, String language, int wordLength, int maxGuesses) {
        this.id = UUID.randomUUID().toString();
        this.gameMode = gameMode;
        this.language = language;
        this.wordLength = wordLength;
        this.maxGuesses = maxGuesses;
        this.createdAt = LocalDateTime.now();
        this.lastSaved = this.createdAt;
        this.game = new StandardGame(language, wordLength);
    }

    public String getId() { return id; }
    public String getGameMode() { return gameMode; }
    public String getLanguage() { return language; }
    public int getWordLength() { return wordLength; }
    public int getMaxGuesses() { return maxGuesses; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastSaved() { return lastSaved; }
    public AbstractGame getGame() { return game; }
    public List<String> getGuesses() { return guesses; }
    public boolean isFinished() { return finished; }
    public boolean isWon() { return won; }

    public void addGuess(String guess) {
        guesses.add(guess.toUpperCase());
        touchTimestamp();
    }

    public void setFinished(boolean finished, boolean won) {
        this.finished = finished;
        this.won = won;
    }
    public void touchTimestamp() { this.lastSaved = LocalDateTime.now(); }

    public String getDisplayTitle() {
        return createdAt.format(TITLE_FMT) + "  •  " + gameMode;
    }

    public String getConfigSummary() {
        return String.format("%s  •  %d Letters  •  %d/%d Guesses",
            language, wordLength, guesses.size(), maxGuesses);
    }
}