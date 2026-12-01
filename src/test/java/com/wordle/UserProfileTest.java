package com.wordle;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    void incrementsGameStatistics() {
        UserProfile profile = new UserProfile();

        assertEquals(0, profile.getGamesPlayed());
        assertEquals(0, profile.getGamesWon());

        profile.incrementGamesPlayed();
        profile.incrementGamesPlayed();
        profile.incrementGamesWon();

        assertEquals(2, profile.getGamesPlayed());
        assertEquals(1, profile.getGamesWon());
    }

    @Test
    void addOrUpdateSaveMovesExistingSaveToFrontWithoutDuplicates() {
        UserProfile profile = new UserProfile();
        SaveGame first = new SaveGame("Classic", "english", 5, 6);
        SaveGame second = new SaveGame("Classic", "english", 5, 6);

        profile.addOrUpdateSave(first);
        profile.addOrUpdateSave(second);
        assertEquals(second.getId(), profile.getSaves().get(0).getId());

        profile.addOrUpdateSave(first);
        assertEquals(2, profile.getSaves().size());
        assertEquals(first.getId(), profile.getSaves().get(0).getId());
    }

    @Test
    void removeSaveDeletesMatchingId() {
        UserProfile profile = new UserProfile();
        SaveGame save = new SaveGame("Classic", "english", 5, 6);

        profile.addOrUpdateSave(save);
        profile.removeSave(save.getId());

        assertTrue(profile.getSaves().isEmpty());
    }

}