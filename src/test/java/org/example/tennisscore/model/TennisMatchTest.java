package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TennisMatchTest {
    TennisMatch tennisMatch = new TennisMatch();


    private void winGame(Side side) {
        for (int i = 0; i < 4; i++) {
            tennisMatch.addPoint(side);
        }
    }

    private void winSet(Side side) {
        for (int i = 0; i < 6; i++) {
            winGame(side);

        }
    }

    private void startTieBreak() {
        for (int i = 0; i < 6; i++) {
            winGame(Side.FIRST);
            winGame(Side.SECOND);

        }
    }

    private void winTieBreaks(Side side) {
        for (int i = 0; i < 7; i++) {
            tennisMatch.addPoint(side);

        }
    }
    @Test
    void addPoint_notToAddNewPointAfterFinishingMatch() {

        winSet(Side.FIRST);
        winSet(Side.SECOND);
        winSet(Side.FIRST);



        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 2)
                .containsEntry(Side.SECOND, 1);

        assertThrows(IllegalStateException.class, () -> tennisMatch.addPoint(Side.FIRST));
    }
    @Test
    void addPoint_2to0ShouldWin() {
        winSet(Side.FIRST);
        winSet(Side.FIRST);


        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 2)
                .containsEntry(Side.SECOND, 0);


    }

    @Test
    void addPoint_2to1ShouldWinMatchWithTieBreak() {
        startTieBreak();
        winTieBreaks(Side.SECOND);
        winSet(Side.FIRST);
        winSet(Side.SECOND);


        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 1)
                .containsEntry(Side.SECOND, 2);


    }

    @Test
    void addPoint_2to1ShouldWinMatch() {
        winSet(Side.FIRST);
        winSet(Side.SECOND);
        winSet(Side.FIRST);


        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 2)
                .containsEntry(Side.SECOND, 1);


    }


    @Test
    void newMatch_shouldHaveZeroPointsOnEachSide() {
        assertThat(tennisMatch.getSetsWon().get(Side.FIRST)).isEqualTo(0);
        assertThat(tennisMatch.getSetsWon().get(Side.SECOND)).isEqualTo(0);
    }

    @Test
    void newMatch_shouldReturnEmptyWinnerWhenThereIsNoWinner() {
        assertThat(tennisMatch.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotFinished() {
        assertThat(tennisMatch.isFinished()).isFalse();
    }

    @Test
    void addPoint_afterFirstSet_matchNotFinished() {
        winSet(Side.FIRST);

        assertThat(tennisMatch.isFinished()).isFalse();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.empty());
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 1)
                .containsEntry(Side.SECOND, 0);
        assertThat(tennisMatch.getCompletedSets()).hasSize(1);
    }

    @Test
    void addPoint_newSetShouldStartFromZero() {
        winSet(Side.FIRST);
        winSet(Side.FIRST);

        assertThat(tennisMatch.getCompletedSets()).hasSize(2);
        SetScore secondSet = tennisMatch.getCompletedSets().get(1);
        assertThat(secondSet.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 0);
    }

    @Test
    void addPoint_completedSetsShouldContainAllSets() {
        winSet(Side.FIRST);
        winSet(Side.SECOND);
        winSet(Side.FIRST);

        assertThat(tennisMatch.getCompletedSets()).hasSize(3);
        assertThat(tennisMatch.getCompletedSets().get(0).getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 0);
        assertThat(tennisMatch.getCompletedSets().get(1).getGames())
                .containsEntry(Side.FIRST, 0)
                .containsEntry(Side.SECOND, 6);
        assertThat(tennisMatch.getCompletedSets().get(2).getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 0);
    }

    @Test
    void addPoint_completedSetsShouldContainTieBreakSet() {
        startTieBreak();
        winTieBreaks(Side.SECOND);

        assertThat(tennisMatch.getCompletedSets()).hasSize(1);
        SetScore tieBreakSet = tennisMatch.getCompletedSets().get(0);
        assertThat(tieBreakSet.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 7);
    }

    @Test
    void addPoint_2to0ShouldWinWithSecond() {
        winSet(Side.SECOND);
        winSet(Side.SECOND);

        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 0)
                .containsEntry(Side.SECOND, 2);
    }

}
