package com.wordle.Gamemodes;

/**
 * Standard game mode.
 * Uses the default functions defined in AbstractGame.
 */
public class StandardGame extends AbstractGame {

    /**
     * Creates a new StandardGame for the specified language and word length.
     *
     * @param language   the language of the word list to use
     * @param wordLength the required length of the target and guessed words
     */
    public StandardGame(String language, int worldLength) {
        super(language, worldLength);
    }
    
}