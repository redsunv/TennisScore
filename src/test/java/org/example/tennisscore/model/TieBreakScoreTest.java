package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class TieBreakScoreTest {

    TieBreakScore tieBreakScore = new TieBreakScore();

    private void pointsTieBreak(Side side, int count) {
        for (int i = 0; i < count; i++) {
            tieBreakScore.addPoint(side);
        }
    }

    @Test
    void addPoint_shouldThrowExceptionAfterFinish() {
        pointsTieBreak(Side.FIRST, 5);
        pointsTieBreak(Side.SECOND, 7);


        assertThrows(IllegalStateException.class, () -> tieBreakScore.addPoint(Side.FIRST));
        assertThat(tieBreakScore.isFinished()).isTrue();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.of(Side.SECOND));
    }


    @Test
    void addPoint_eightToSix_shouldFinish() {
        pointsTieBreak(Side.FIRST, 6);
        pointsTieBreak(Side.SECOND, 6);
        pointsTieBreak(Side.FIRST, 2);


        assertThat(tieBreakScore.isFinished()).isTrue();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.of(Side.FIRST));
    }

    @Test
    void addPoint_eightToSix_shouldFinishWithSecondWinner() {
        pointsTieBreak(Side.FIRST, 6);
        pointsTieBreak(Side.SECOND, 6);
        pointsTieBreak(Side.SECOND, 2);

        assertThat(tieBreakScore.isFinished()).isTrue();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.of(Side.SECOND));
    }

    @Test
    void addPoint_sevenToSix_shouldNotFinish() {
        pointsTieBreak(Side.FIRST, 6);
        pointsTieBreak(Side.SECOND, 6);
        pointsTieBreak(Side.FIRST, 1);


        assertThat(tieBreakScore.isFinished()).isFalse();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void addPoint_sevenToFive_shouldFinishWithFirstWinner() {
        pointsTieBreak(Side.FIRST, 5);
        pointsTieBreak(Side.SECOND, 5);
        pointsTieBreak(Side.FIRST, 2);

        assertThat(tieBreakScore.isFinished()).isTrue();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.of(Side.FIRST));
    }

    @Test
    void addPoint_sevenToZero_shouldFinishWithFirstWinner() {
        pointsTieBreak(Side.FIRST, 7);

        assertThat(tieBreakScore.isFinished()).isTrue();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.of(Side.FIRST));
    }


    @Test
    void addPoint_shouldIncreaseOnlyScoringSide() {
        pointsTieBreak(Side.FIRST, 1);
        assertThat(tieBreakScore.getTieBreakPoints().get(Side.FIRST)).isEqualTo(1);
        assertThat(tieBreakScore.getTieBreakPoints().get(Side.SECOND)).isEqualTo(0);
        assertThat(tieBreakScore.isFinished()).isFalse();
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.empty());
    }


    @Test
    void newGame_shouldHaveZeroPointsOnEachSide() {
        assertThat(tieBreakScore.getTieBreakPoints().get(Side.FIRST)).isEqualTo(0);
        assertThat(tieBreakScore.getTieBreakPoints().get(Side.SECOND)).isEqualTo(0);
    }

    @Test
    void winner_shouldReturnEmptyWinnerWhenThereIsNoWinner() {
        assertThat(tieBreakScore.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotFinished() {
        assertThat(tieBreakScore.isFinished()).isFalse();
    }

}
