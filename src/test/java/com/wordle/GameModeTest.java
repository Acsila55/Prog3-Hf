package com.wordle;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.wordle.Gamemodes.AbstractGame;
import com.wordle.Gamemodes.HardGame;
import com.wordle.Gamemodes.MediumGame;
import com.wordle.Gamemodes.StandardGame;
import com.wordle.Gamemodes.Game.LetterState;

class GameModesTest {

    private void setTargetWord(AbstractGame game, String word) throws Exception {
        Field field = AbstractGame.class.getDeclaredField("targetWord");
        field.setAccessible(true);
        field.set(game, word);
    }

    @Test
    void standardGameMarksCorrectPresentAndAbsent() throws Exception {
        StandardGame game = new StandardGame("english", 5);
        setTargetWord(game, "apple");

        LetterState[] result = game.guessWord("alibi");

        assertArrayEquals(
            new LetterState[] {
                LetterState.CORRECT,
                LetterState.PRESENT,
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT
            },
            result
        );
    }

    @Test
    void standardGamePreventsDuplicateGuesses() {
        StandardGame game = new StandardGame("english", 5);
        String goal = game.getGoalWord();

        assertTrue(game.isWordValid(goal));
        assertFalse(game.hasAlreadyBeenGuessed(goal));

        game.guessWord(goal);

        assertTrue(game.hasAlreadyBeenGuessed(goal));
        assertFalse(game.isWordValid(goal));
    }

    @Test
    void mediumGameNeverMarksPresent() throws Exception {
        MediumGame game = new MediumGame("english", 5);
        setTargetWord(game, "apple");

        LetterState[] result = game.guessWord("alibi");

        assertArrayEquals(
            new LetterState[] {
                LetterState.CORRECT,
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT
            },
            result
        );
    }

    @Test
    void hardGameRequiresKeepingPreviouslyCorrectLetters() throws Exception {
        HardGame game = new HardGame("english", 5);
        setTargetWord(game, "apple");

        // Find two valid words from the collection: one that starts with 'a' and one that doesn't
        String goal = "apple";
        game.guessWord("audio");

        // 'a' at index 0 was CORRECT, so a guess without 'a' at index 0 must be rejected
        assertFalse(game.isWordValid("berry"));
        assertTrue(game.isWordValid(goal));
    }

}