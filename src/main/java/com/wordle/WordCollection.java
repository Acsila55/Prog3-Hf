package com.wordle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Manages a collection of words of a specific language and length.
 * Words are loaded from a text file organized by language and length.
 * This class is used to check whether a word is in the collection and to give a random word from the collection
 */
public class WordCollection {
    private final String language;
    private final int wordLength;
    private final List<String> wordList = new ArrayList<>();  // for random word
    private final Set<String> wordSet = new HashSet<>();    // for word validation
    private final Random random = new Random();

    /**
     * Creates a new WordCollection and loads words for the given language and word length. 
     *
     * @param language   the language of the words in this collection
     * @param wordLength the length of words in this collection
     */
    public WordCollection(String language, int wordLength) {
        this.language = language;
        this.wordLength = wordLength;
        load();
    }

    /**
     * Returns a randomly selected word from the collection.
     *
     * @return a random word from this collection
     */
    public String getRandomWord() {
        return wordList.get(random.nextInt(wordList.size()));
    }

    /**
     * Checks whether the specified word exists in this collection.
     *
     * @param word the word to validate
     * @return true if the word is in the collection, false otherwise
     */
    public boolean isValidWord(String word) {
        return word.length() == wordLength && wordSet.contains(word);
    }

    /**
     * Returns the total number of words in this collection.
     *
     * @return the number of words in the collection
     */
    public int getWordCount() {
        return wordList.size();
    }

    /**
     * Loads the words into the collection from a file.
     * There is one word per line in the file.
     * 
     * @throws UncheckedIOException if it couldn't load the words from the file
     */
    private void load() {
        try {
            List<String> lines = Files.readAllLines(getFilePath());

            for (String line : lines) {
                String word = line.trim();
                if (!word.isEmpty()) {
                    wordList.add(word);
                    wordSet.add(word);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load word list from " + getFilePath(), e);
        }
    }

    /**
     * Returns the Path for the word list file
     * 
     * @return the Path to the word list text file
     */
    private Path getFilePath() {
        return Paths.get("src/main/resources/words/" + language + String.format("%02d", wordLength) + ".txt");
    }

}
