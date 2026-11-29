package com.wordle;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserProfile implements Serializable {
    private static final long serialVersionUID = 4L;

    public static final List<String[]> ALL_ACHIEVEMENTS = List.of(
        new String[]{"FIRST_GAME", "First Word", "Start your very first Wordle game."},
        new String[]{"FIRST_WIN", "Wordsmith", "Solve a puzzle before running out of tries."}
    );

    private int gamesPlayed = 0;
    private int gamesWon = 0;
    private final Set<String> unlockedAchievements = new HashSet<>();
    private final List<SaveGame> saves = new ArrayList<>();

    public UserProfile() {}

    public int getGamesPlayed() { return gamesPlayed; }
    public int getGamesWon() { return gamesWon; }
    public Set<String> getUnlockedAchievements() { return unlockedAchievements; }
    public List<SaveGame> getSaves() { return saves; }

    public void incrementGamesPlayed() { gamesPlayed++; }
    public void incrementGamesWon() { gamesWon++; }
    public void unlockAchievement(String id) { unlockedAchievements.add(id); }

    public void addOrUpdateSave(SaveGame save) {
        saves.removeIf(s -> s.getId().equals(save.getId()));
        saves.add(0, save);
    }

    public void removeSave(String id) {
        saves.removeIf(s -> s.getId().equals(id));
    }
}