package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class GameScoreTest {
    GameScore gameScore = new GameScore();


    private void pointsGame(Side side, int count){
        for (int i = 0; i < count; i++) {
            gameScore.addPoint(side);

        }
    }

    @Test
    void  addPoint_shouldWinGameWhenOpponentHasLessThanForty(){

       pointsGame(Side.FIRST,4);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.FIRST,Point.FORTY)
                .containsEntry(Side.SECOND,Point.ZERO);

    }
    @Test
    void  addPoint_shouldWinGameWhenOpponentHasLessPoints(){

        pointsGame(Side.SECOND,4);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.SECOND,Point.FORTY)
                .containsEntry(Side.FIRST,Point.ZERO);

    }


    @Test
    void  addPoint_shouldWinGameWhenFirstHasThirtyAndSecondHasForty(){

        pointsGame(Side.SECOND,2);
        pointsGame(Side.FIRST,2);
        pointsGame(Side.SECOND,2);

        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.FIRST,Point.THIRTY)
                .containsEntry(Side.SECOND,Point.FORTY);

    }
@Test
void  addPoint_shouldHaveDeuceGameWhenFirstAndSecondHaveTheSamePoints(){

    pointsGame(Side.SECOND,3);
    pointsGame(Side.FIRST,3);

    assertThat(gameScore.isFinished()).isFalse();
    assertThat(gameScore.winner()).isEqualTo(Optional.empty());
    assertThat(gameScore.getPoints())
            .containsEntry(Side.FIRST,Point.FORTY)
            .containsEntry(Side.SECOND,Point.FORTY);
}

    @Test
    void  addPoint_shouldNotWinAfterLosingAndRegainingAdvantage(){

        pointsGame(Side.SECOND,3);
        pointsGame(Side.FIRST,3);
        pointsGame(Side.SECOND,1);


        assertThat(gameScore.isFinished()).isFalse();
        assertThat(gameScore.winner()).isEqualTo(Optional.empty());
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

    }
    @Test
    void  addPoint_shouldWinAfterTwoAdvantage(){

        pointsGame(Side.SECOND, 3);
        pointsGame(Side.FIRST, 3);
        pointsGame(Side.SECOND, 1);
        pointsGame(Side.FIRST, 1);
        pointsGame(Side.SECOND, 2);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

    } @Test
    void  addPoint_shouldSecondLosesAdvantage(){

        pointsGame(Side.SECOND, 3);
        pointsGame(Side.FIRST, 3);
        pointsGame(Side.SECOND, 1);
        pointsGame(Side.FIRST, 1);

        assertThat(gameScore.isFinished()).isFalse();
        assertThat(gameScore.winner()).isEqualTo(Optional.empty());
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.FORTY);

    }
    @Test
    void addPoint_shouldNotAddNewPointsAfterWinningAndWinnerDoesntChange() {

        pointsGame(Side.SECOND, 3);
        pointsGame(Side.FIRST, 3);
        pointsGame(Side.SECOND, 1);
        pointsGame(Side.FIRST, 1);
        pointsGame(Side.SECOND, 2);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

        assertThrows(IllegalStateException.class,() -> gameScore.addPoint(Side.FIRST));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

    } @Test
    void addPoint_shouldTrowExceptionWhenFirstAndSecondHaveADVANTAGE() {
        GameScore game = new GameScore();
       game.getPoints().put(Side.SECOND,Point.ADVANTAGE);
        game.getPoints().put(Side.FIRST, Point.ADVANTAGE);

        assertThrows(IllegalStateException.class, () -> game.addPoint(Side.FIRST));



    } @Test
    void addPoint_shouldTrowExceptionWhenFirstHasADVANTAGEAndSecondHasZero() {
        GameScore game = new GameScore();
       game.getPoints().put(Side.SECOND,Point.ZERO);
        game.getPoints().put(Side.FIRST, Point.ADVANTAGE);

        assertThrows(IllegalStateException.class, () -> game.addPoint(Side.FIRST));



    }




    @Test
    void isFinished_shouldReturnFalseWhenGameIsNotisFinished(){
        assertThat(gameScore.isFinished()).isFalse();
    }

    @Test
    void winner_shouldReturnEmptyWinnerWhenThereIsNoWinner(){
        assertThat(gameScore.winner()).isEqualTo(Optional.empty());
    }

    @Test
    void newGame_shouldHaveZeroPointsOnEachSide(){
        assertThat(gameScore.getPoints().get(Side.FIRST)).isEqualTo(Point.ZERO);
        assertThat(gameScore.getPoints().get(Side.SECOND)).isEqualTo(Point.ZERO);
    }


}
