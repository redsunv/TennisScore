package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SetScoreTest {
    SetScore setScore = new SetScore();

    private void winGame(Side side){
        for (int i = 0; i < 4; i++) {
            setScore.addPoint(side);
        }
    }

    private void winGames(Side side, int count){
        for (int i = 0; i < count; i++) {
            winGame(side);
        }
    }

    private void startTieBreak(){
        for (int i = 0; i < 6; i++) {
            winGame(Side.FIRST);
            winGame(Side.SECOND);

        }
    }
    private void winTieBreaks(Side side){
        for (int i = 0; i < 7; i++) {
            setScore.addPoint(side);

        }
    }
    private void pointsTieBreak(Side side, int count) {
        for (int i = 0; i < count; i++) {
            setScore.addPoint(side);

        }
    }





    @Test
    void set_4to6_shouldFinish() {

      winGames(Side.FIRST,4);
      winGames(Side.SECOND,6);
        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 4)
                .containsEntry(Side.SECOND, 6);




    }


    @Test
    void addTieBreakPoints_shouldFinishSet() {

        startTieBreak();

        assertThat(setScore.isTieBreak()).isTrue();

        winTieBreaks(Side.FIRST);
        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 7)
                .containsEntry(Side.SECOND, 6);


    }

    @Test
    void addPoint_whenIsTieBreakIsTrueAndSetIsNotFinish() {

        startTieBreak();
        assertThat(setScore.isTieBreak()).isTrue();


        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());

        pointsTieBreak(Side.FIRST,1);

        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 6);
    }


    @Test
    void addPoint_firstWinsSetWhen6To4() {
        winGames(Side.FIRST,4);
        winGames(Side.SECOND,4);
        winGames(Side.FIRST,2);





        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND,4);

    }

    @Test
    void addPoint_sixToFive_setNotFinished() {

        winGames(Side.FIRST,4);
        winGames(Side.SECOND,3);
        winGames(Side.FIRST,1);
        winGames(Side.SECOND,2);
        winGames(Side.FIRST,1);


        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 5);

    }

    @Test
    void addPoint_sixToSix_setNotFinished() {

        winGames(Side.FIRST, 5);
        winGames(Side.SECOND, 6);
        winGames(Side.FIRST, 1);

        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 6);

    }

    @Test
    void addPoint_fiveToSeven_setFinished() {

        winGames(Side.FIRST, 3);
        winGames(Side.SECOND, 5);
        winGames(Side.FIRST, 2);
        winGames(Side.SECOND, 2);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 5)
                .containsEntry(Side.SECOND, 7);

    }

    @Test
    void addPoint_notToAddNewPointAfterFinishingSet() {


        winGames(Side.FIRST, 5);
        winGames(Side.SECOND, 4);
        winGames(Side.FIRST, 1);


        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 4);

        assertThrows(IllegalStateException.class, () -> setScore.addPoint(Side.FIRST));
    }

    @Test
    void newGame_shouldHaveZeroPointsOnEachSide() {
        assertThat(setScore.getGames().get(Side.FIRST)).isEqualTo(0);
        assertThat(setScore.getGames().get(Side.SECOND)).isEqualTo(0);
    }

    @Test
    void winner_shouldReturnEmptyWinnerWhenThereIsNoWinner() {
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotFinished() {
        assertThat(setScore.isFinished()).isFalse();
    }

    @Test
    void addPoint_sixToZero_setFinished() {
        winGames(Side.FIRST, 6);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 0);
    }

    @Test
    void addPoint_sevenToFive_setFinished() {
        winGames(Side.FIRST, 5);
        winGames(Side.SECOND, 5);
        winGames(Side.FIRST, 2);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 7)
                .containsEntry(Side.SECOND, 5);
    }

    @Test
    void addTieBreakPoints_sevenToSix_setNotFinished() {
        startTieBreak();

        pointsTieBreak(Side.FIRST, 6);
        pointsTieBreak(Side.SECOND, 6);
        pointsTieBreak(Side.FIRST, 1);

        assertThat(setScore.isTieBreak()).isTrue();
        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 6);
    }

    @Test
    void addTieBreakPoints_eightToSix_setFinished() {
        startTieBreak();

        pointsTieBreak(Side.FIRST, 6);
        pointsTieBreak(Side.SECOND, 6);
        pointsTieBreak(Side.FIRST, 2);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.isTieBreak()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 7)
                .containsEntry(Side.SECOND, 6);
    }

    @Test
    void addTieBreakPoints_shouldFinishSetWithSecondWinner() {
        startTieBreak();

        winTieBreaks(Side.SECOND);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST, 6)
                .containsEntry(Side.SECOND, 7);
    }

}
