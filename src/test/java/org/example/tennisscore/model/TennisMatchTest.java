package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class TennisMatchTest {
    TennisMatch tennisMatch = new TennisMatch();

    private void point(Side side) {
        tennisMatch.addPoint(side);
    }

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

    @Test
    void addPoint_2to1ShouldWinMatch() {
        winSet(Side.FIRST);
        winSet(Side.SECOND);
        winSet(Side.FIRST);


        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(tennisMatch.getSetsWin())
                .containsEntry(Side.FIRST, 2)
                .containsEntry(Side.SECOND, 1);


    }


    @Test
    void newMatch_shouldHaveZeroPointsOnEachSide() {
        assertThat(tennisMatch.getSetsWin().get(Side.FIRST)).isEqualTo(0);
        assertThat(tennisMatch.getSetsWin().get(Side.SECOND)).isEqualTo(0);
    }

    @Test
    void newMatch_shouldReturnEmptyWinnerWhenThereIsNoWinner() {
        assertThat(tennisMatch.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotisFinished() {
        assertThat(tennisMatch.isFinished()).isFalse();
    }
}
