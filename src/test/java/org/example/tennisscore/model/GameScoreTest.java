package org.example.tennisscore.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;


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
