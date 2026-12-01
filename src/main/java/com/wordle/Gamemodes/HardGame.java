package com.wordle.Gamemodes;

/**
 * Hard difficulty game mode.
 * Any letter previously revealed as CORRECT must be kept in the same position in all later guesses.
 */
public class HardGame extends AbstractGame {

    /**
     * Creates a new HardGame for the specified language and word length.
     *
     * @param language   the language of the word list to use
     * @param wordLength the required length of the target and guessed words
     */
    public HardGame(String language, int wordLength) {
        super(language, wordLength);
    }

    /**
     * Checks whether the word is valid under standard rules and satisfies
     * hard mode constraints.
     *
     * @param guessedWord the word to validate
     * @return true if the word is valid and keeps all previously found
     *         CORRECT letters in their positions, false otherwise
     */
    @Override
    public boolean isWordValid(String guessedWord) {
        return super.isWordValid(guessedWord) && isWordValidHard(guessedWord);
    }

    /**
     * Verifies that every position guessed as CORRECT in the previous guess
     * is presen in the new guessed word.
     *
     * @param guessedWord the word to check against the previous guess
     * @return true if all previously discovered CORRECT letters are kept in
     *         place, false otherwise
     */
    private boolean isWordValidHard(String guessedWord) {
        if (guessedWords.isEmpty()) {
            return true;
        }

        String previousGuess = getPreviousGuess();

        for (int i = 0; i < wordLength; i++) {
            if (previousGuess.charAt(i) == targetWord.charAt(i)
                    && guessedWord.charAt(i) != targetWord.charAt(i)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns the last submitted guess.
     *
     * @return the last word in the guessed words list
     */
    private String getPreviousGuess() {
        return guessedWords.get(guessedWords.size() - 1);
    }

}
