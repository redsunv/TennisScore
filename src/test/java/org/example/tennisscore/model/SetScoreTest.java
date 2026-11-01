package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SetScoreTest {
    private void pointsGame(Side side, int count){
        for (int i = 0; i < count; i++) {
            setScore.addGame(side);

        }
    }
    @Test
    void set_6to4_shouldFinish() {
        pointsGame(Side.FIRST,5);
        pointsGame(Side.SECOND,4);
        pointsGame(Side.FIRST,1);


        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
    }
    SetScore setScore = new SetScore();
   @Test
    void tieBreak_7to6_shouldNotFinish() {
    pointsGame(Side.FIRST,5);
       pointsGame(Side.SECOND,6);
       pointsGame(Side.FIRST,1);

       assertThat(setScore.isTieBreak()).isTrue();
       pointsGame(Side.FIRST,5);
       pointsGame(Side.SECOND,6);
       pointsGame(Side.FIRST,2);

       assertThat(setScore.isFinished()).isFalse();
       assertThat(setScore.isTieBreak()).isTrue();
   }
    @Test
    void  addTieBreakPoints_shouldFinishSet(){

        pointsGame(Side.FIRST,5);
        pointsGame(Side.SECOND,6);
        pointsGame(Side.FIRST,1);

        assertThat(setScore.isTieBreak()).isTrue();

        pointsGame(Side.FIRST,7);



        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,7)
                .containsEntry(Side.SECOND,6);

    }
    @Test
    void   addPoint_whenIsTieBreakIsTrue(){

        pointsGame(Side.FIRST,5);
        pointsGame(Side.SECOND,6);
        pointsGame(Side.FIRST,1);

       assertThat(setScore.isTieBreak()).isTrue();


        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,6);

    }
@Test
    void  addGame_shouldWinSetWhenOpponentHasTwoPointsDifferent(){

    pointsGame(Side.FIRST,6);


        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,0);

    }

    @Test
    void  addGame_firstWinsSetWhen6To4(){

        pointsGame(Side.FIRST,4);
        pointsGame(Side.SECOND,4);
        pointsGame(Side.FIRST,2);



        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,4);

    }

    @Test
    void  addGame_sixToFive_setNotFinished(){

        pointsGame(Side.SECOND,5);
        pointsGame(Side.FIRST,6);


        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,5);

    }@Test
    void  addGame_sixToSix_setNotFinished(){

        pointsGame(Side.FIRST,5);
        pointsGame(Side.SECOND,6);
        pointsGame(Side.FIRST,1);

        assertThat(setScore.isFinished()).isFalse();
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,6);

    }
    @Test
    void  addGame_fiveToSeven_setFinished(){

        pointsGame(Side.FIRST,3);
        pointsGame(Side.SECOND,5);
        pointsGame(Side.FIRST,2);
        pointsGame(Side.SECOND,2);

        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,5)
                .containsEntry(Side.SECOND,7);

    }
    @Test
    void addPoint_notToAddNewPointAfterFinishingSet() {


        pointsGame(Side.FIRST,5);
        pointsGame(Side.SECOND,4);
        pointsGame(Side.FIRST,1);


        assertThat(setScore.isFinished()).isTrue();
        assertThat(setScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(setScore.getGames())
                .containsEntry(Side.FIRST,6)
                .containsEntry(Side.SECOND,4);

        assertThrows(IllegalStateException.class, () -> setScore.addGame(Side.FIRST));
    }

    @Test
    void newGame_shouldHaveZeroPointsOnEachSide() {
        assertThat(setScore.getGames().get(Side.FIRST)).isEqualTo(0);
        assertThat(setScore.getGames().get(Side.SECOND)).isEqualTo(0);
    }
    @Test
    void winner_shouldReturnEmptyWinnerWhenThereIsNoWinner(){
        assertThat(setScore.winner()).isEqualTo(Optional.empty());
    }
    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotisFinished(){
        assertThat(setScore.isFinished()).isFalse();
    }

}
