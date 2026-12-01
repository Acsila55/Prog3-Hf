package com.wordle;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.Test;

class SaveGameTest {

    @Test
    void addGuessStoresUppercaseAndUpdatesSummary() {
        SaveGame save = new SaveGame("Classic", "english", 5, 6);

        save.addGuess("apple");

        assertEquals(1, save.getGuesses().size());
        assertEquals("APPLE", save.getGuesses().get(0));
        assertTrue(save.getConfigSummary().contains("1/6 Guesses"));
    }

    @Test
    void setFinishedUpdatesCompletionAndWinState() {
        SaveGame save = new SaveGame("Classic", "english", 5, 6);

        assertFalse(save.isFinished());
        assertFalse(save.isWon());

        save.setFinished(true, true);

        assertTrue(save.isFinished());
        assertTrue(save.isWon());
    }

    @Test
    void saveGameSurvivesSerializationAndRestoresWordCollection() throws Exception {
        SaveGame original = new SaveGame("Classic", "english", 5, 6);
        original.addGuess("apple");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }

        SaveGame restored;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            restored = (SaveGame) ois.readObject();
        }

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getGuesses(), restored.getGuesses());
        assertEquals(original.getGame().getGoalWord(), restored.getGame().getGoalWord());
        assertTrue(restored.getGame().isWordValid(restored.getGame().getGoalWord()));
    }

}