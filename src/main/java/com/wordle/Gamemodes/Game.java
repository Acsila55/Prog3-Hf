package com.wordle.Gamemodes;

import java.io.Serializable;

/**
 * Defines the core interface for the gamemodes, including word guessing
 * and input validation. Extends Serializable so game states can be saved.
 */
public interface Game extends Serializable {

    /**
     * Represents the correctness of a single letter in a guessed word.
     */
    public enum LetterState {
        /** The letter is in the target word and in the correct position. */
        CORRECT,
        /** The letter is in the target word, but in a different position. */
        PRESENT,
        /** The letter is not in the target word. */
        ABSENT,
    }

    /**
     * Check the guessed word against the target word.
     *
     * @param guessedWord the word guessed by the player
     * @return an array of LetterState values for each letter in guessedWord
     */
    public LetterState[] guessWord(String guessedWord);

    /**
     * Checks whether the given word is allowed as a valid guess.
     *
     * @param guessedWord the word to validate
     * @return true if the word is valid, false otherwise
     */
    public boolean isWordValid(String guessedWord);

}
