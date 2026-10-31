package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class GameScoreTest {
    GameScore gameScore = new GameScore();
    @Test
    void  addPoint_shouldWinGameWhenOpponentHasLessThanForty(){

        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.FIRST);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.FIRST,Point.FORTY)
                .containsEntry(Side.SECOND,Point.ZERO);

    }
    @Test
    void  addPoint_shouldWinGameWhenOpponentHasLessPoints(){

        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);

        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.SECOND,Point.FORTY)
                .containsEntry(Side.FIRST,Point.ZERO);

    }


    @Test
    void  addPoint_shouldWinGameWhenFirstHasThirtyAndSecondHasForty(){

        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);

        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints())
                .containsEntry(Side.FIRST,Point.THIRTY)
                .containsEntry(Side.SECOND,Point.FORTY);

    }
@Test
void  addPoint_shouldHaveDeuceGameWhenFirstAndSecondHaveTheSamePoints(){

    gameScore.addPoint(Side.SECOND);
    gameScore.addPoint(Side.FIRST);
    gameScore.addPoint(Side.SECOND);
    gameScore.addPoint(Side.FIRST);
    gameScore.addPoint(Side.SECOND);
    gameScore.addPoint(Side.FIRST);

    assertThat(gameScore.isFinished()).isFalse();
    assertThat(gameScore.winner()).isEqualTo(Optional.empty());
    assertThat(gameScore.getPoints())
            .containsEntry(Side.FIRST,Point.FORTY)
            .containsEntry(Side.SECOND,Point.FORTY);
}

    @Test
    void  addPoint_shouldNotWinAfterLosingAndRegainingAdvantage(){

        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        assertThat(gameScore.isFinished()).isFalse();
        assertThat(gameScore.winner()).isEqualTo(Optional.empty());
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

    }
    @Test
    void  addPoint_shouldWinAfterTwoAdvantage(){

        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);
        assertThat(gameScore.isFinished()).isTrue();
        assertThat(gameScore.winner()).isEqualTo(Optional.of(Side.SECOND));
        assertThat(gameScore.getPoints()).containsEntry(Side.FIRST, Point.FORTY)
                .containsEntry(Side.SECOND, Point.ADVANTAGE);

    }
    @Test
    void addPoint_shouldNotAddNewPointsAfterWinningAndWinnerDoesntChange() {

        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.FIRST);
        gameScore.addPoint(Side.SECOND);
        gameScore.addPoint(Side.SECOND);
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
