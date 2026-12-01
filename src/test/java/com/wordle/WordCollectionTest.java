package com.wordle;

import static org.junit.jupiter.api.Assertions.*;

import java.io.UncheckedIOException;

import org.junit.jupiter.api.Test;

class WordCollectionTest {

    @Test
    void loadsWordsAndReturnsValidRandomWord() {
        WordCollection collection = new WordCollection("english", 5);

        assertTrue(collection.getWordCount() > 0);

        String randomWord = collection.getRandomWord();
        assertNotNull(randomWord);
        assertEquals(5, randomWord.length());
        assertTrue(collection.isValidWord(randomWord));
    }

    @Test
    void rejectsWrongLengthAndUnknownWords() {
        WordCollection collection = new WordCollection("english", 5);

        assertFalse(collection.isValidWord("cat"));
        assertFalse(collection.isValidWord("abcdef"));
        assertFalse(collection.isValidWord("zzzzz"));
    }

    @Test
    void throwsWhenWordListFileDoesNotExist() {
        assertThrows(UncheckedIOException.class, () -> {
            new WordCollection("nonexistent", 5);
        });
    }

}