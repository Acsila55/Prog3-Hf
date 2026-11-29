package com.wordle.Gamemodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wordle.WordCollection;

/**
 * Base implementation of a Wordle game that specific game modes extend from.
 * Manages the target word, word validation, previously guessed words,
 * and the evaluated states of guessed letters.
 */
public class AbstractGame implements Game {
    protected final String language;
    protected transient WordCollection wordCollection;

    protected final String targetWord;
    protected final int wordLength;

    protected final List<String> guessedWords;
    protected final Map<Character, LetterState> letterStates;

    /**
     * Creates a new AbstractGame for the specified language and word length,
     * selecting a random target word from the corresponding WordCollection.
     *
     * @param language   the language of the word list to use
     * @param wordLength the required length of the target and guessed words
     */
    public AbstractGame(String language, int wordLength) {
        this.language = language;
        this.wordLength = wordLength;
        this.wordCollection = new WordCollection(language, wordLength);
        this.targetWord = wordCollection.getRandomWord();
        this.guessedWords = new ArrayList<>();
        this.letterStates = new HashMap<>();
    }

    /**
     * Returns the word collection.
     * If the word collection is null due to deserialization creates a new one 
     *
     * @return the WordCollection with this game's language and word length
     */
    protected WordCollection getWordCollection() {
        if (wordCollection == null) {
            wordCollection = new WordCollection(language, wordLength);
        }
        return wordCollection;
    }

    /**
     * Evaluates a guessed word against the target word, records the guess,
     * and updates the letter states.
     *
     * @param guessedWord the word guessed by the player
     * @return an array of LetterState values for each letter guessedWord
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
            else if (targetWord.indexOf(guessChar) != -1) {
                ls = LetterState.PRESENT;
            }

            result[i] = ls;
            letterStates.put(guessChar, ls);
        }

        guessedWords.add(guessedWord);

        return result;
    }

    /**
     * Checks whether the specified word exists in the word collection and
     * has not already been guessed in this game.
     *
     * @param guessedWord the word to validate
     * @return true if the word is valid and has not been guessed yet,
     *         false otherwise
     */
    @Override
    public boolean isWordValid(String guessedWord) {
        return getWordCollection().isValidWord(guessedWord)
            && !guessedWords.contains(guessedWord);
    }

    /**
     * Checks whether the specified word has already been guessed in this game.
     *
     * @param guessedWord the word to check
     * @return true if the word was previously guessed, false otherwise
     */
    public boolean hasAlreadyBeenGuessed(String guessedWord) {
        return guessedWords.contains(guessedWord);
    }

    /**
     * Returns the language of this game's word collection
     *
     * @return the game language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Returns the length of words used in this game.
     *
     * @return the word length
     */
    public int getWordLength() {
        return wordLength;
    }

    /**
     * Returns the target word that the player is trying to guess.
     *
     * @return the goal word
     */
    public String getGoalWord() {
        return targetWord;
    }
}