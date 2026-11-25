package org.example.tennisscore.service;

import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.MatchNotFinishedException;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class CurrentMatchTest {
    private CurrentMatch currentMatch;


    private void winGame(TennisMatch tennisMatch,Side side) {
        for (int i = 0; i < 4; i++) {
            tennisMatch.addPoint(side);
        }
    }

    private void winSet(TennisMatch tennisMatch, Side side) {
        for (int i = 0; i < 6; i++) {
            winGame(tennisMatch,side);

        }
    }

    @Test
    void getPlayer_shouldReturnPlayerOfSide() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        Player result = currentMatch.getPlayer(Side.FIRST);
        assertEquals(player, result);

    }

    @Test
    void getPlayer_shouldReturnSecondPlayerOfSide() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        Player result = currentMatch.getPlayer(Side.SECOND);
        assertEquals(player1, result);

    }

    @Test
    void getSideOfName_shouldReturnFirstNameSide() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        Side result = currentMatch.getSideOfName(player.getName());
        assertEquals(Side.FIRST, result);

    }

    @Test
    void getSideOfName_shouldReturnSecondNameSide() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        Side result = currentMatch.getSideOfName(player1.getName());
        assertEquals(Side.SECOND, result);


    }

    @Test
    void getSideOfName_shouldThrowPlayerNotFoundExceptionIfNameUnknown() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        assertThrows(
                NotFoundException.class,
                () -> currentMatch.getSideOfName("Неизвестный игрок"));
    }

    @Test
    void getWinner_shouldReturnException() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);

        MatchNotFinishedException exception = assertThrows(
                MatchNotFinishedException.class,
                () -> currentMatch.winnerPlayer());

        assertEquals("Матч ещё не завершён", exception.getMessage());
    }

    @Test
    void getWinner_shouldReturnPlayer() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);
        TennisMatch tennisMatch = currentMatch.getTennisMatch();

        winSet(tennisMatch,Side.FIRST);
        winSet(tennisMatch,Side.FIRST);


        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.FIRST));
        assertThat(tennisMatch.getSetsWon())
                .containsEntry(Side.FIRST, 2)
                .containsEntry(Side.SECOND, 0);

        Player winner = currentMatch.winnerPlayer();

        assertEquals(player.getName(), winner.getName());

    }

    @Test
    void getWinner_shouldReturnSecondPlayer() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        currentMatch = new CurrentMatch(player, player1);
        TennisMatch tennisMatch = currentMatch.getTennisMatch();

        winSet(tennisMatch, Side.SECOND);
        winSet(tennisMatch, Side.SECOND);

        assertThat(tennisMatch.isFinished()).isTrue();
        assertThat(tennisMatch.winner()).isEqualTo(Optional.of(Side.SECOND));

        Player winner = currentMatch.winnerPlayer();

        assertEquals(player1.getName(), winner.getName());
    }

}
