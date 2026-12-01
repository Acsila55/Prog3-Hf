package com.wordle.Gamemodes;

/**
 * Medium difficulty game mode.
 * Behaves like the standard game, except letters in the wrong position are
 * not marked as PRESENT—only exact matches are marked CORRECT, and all other
 * letters are marked ABSENT.
 */
public class MediumGame extends AbstractGame {

    /**
     * Creates a new MediumGame for the specified language and word length.
     *
     * @param language   the language of the word list to use
     * @param wordLength the required length of the target and guessed words
     */
    public MediumGame(String language, int wordLength) {
        super(language, wordLength);
    }

    /**
     * Evaluates a guessed word against the target word, records the guess,
     * and updates the tracked letter states. Unlike the standard game, letters
     * are only marked as CORRECT or ABSENT, never PRESENT.
     *
     * @param guessedWord the word guessed by the player
     * @return an array of LetterState values corresponding to each character
     *         position in guessedWord
     */
    @Override
    public LetterState[] guessWord(String guessedWord) {
        LetterState[] result = new LetterState[wordLength];

        for (int i = 0; i < wordLength; i++) {
            char guessChar = guessedWord.charAt(i);
            char goalChar = targetWord.charAt(i);

            LetterState ls = LetterState.ABSENT;

            if (guessChar == goalChar) {
                ls = LetterState.CORRECT;
            }

            result[i] = ls;
            letterStates.put(guessChar, ls);
        }

        guessedWords.add(guessedWord);

        return result;
    }

}
