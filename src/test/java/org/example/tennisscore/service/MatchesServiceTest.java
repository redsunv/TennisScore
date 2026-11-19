package org.example.tennisscore.service;


import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.dto.match.CurrentMatchResponseDto;
import org.example.tennisscore.dto.player.PlayerScoreDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.model.Point;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class MatchesServiceTest {

    private PlayerService playerService;
    private MatchesService matchesService;

    @BeforeEach
    void setUp() {
        playerService = mock(PlayerService.class);
        matchesService = new MatchesService(playerService, matchDao);
    }

    private void winGame(TennisMatch tennisMatch, Side side) {
        for (int i = 0; i < 4; i++) {
            tennisMatch.addPoint(side);
        }
    }

    private void winSet(TennisMatch tennisMatch, Side side) {
        for (int i = 0; i < 6; i++) {
            winGame(tennisMatch, side);

        }
    }

    private void startTieBreak(TennisMatch tennisMatch) {
        for (int i = 0; i < 6; i++) {
            winGame(tennisMatch, Side.FIRST);
            winGame(tennisMatch, Side.SECOND);

        }
    }

    private void pointsTieBreak(TennisMatch tennisMatch, Side side, int count) {
        for (int i = 0; i < count; i++) {
            tennisMatch.addPoint(side);

        }
    }


    private void winTieBreaks(TennisMatch tennisMatch, Side side) {
        for (int i = 0; i < 7; i++) {
            tennisMatch.addPoint(side);

        }
    }

    @Test
    public void createActiveMatch_shouldReturnActiveMatchMatch() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        CurrentMatch match = matchesService.createActiveMatch(player, player1);

        assertThat(match).isNotNull();
        assertThat(match.getId()).isNotNull();
        assertThat(match.getPlayer(Side.FIRST)).isSameAs(player);
        assertThat(match.getPlayer(Side.SECOND)).isSameAs(player1);


    }


    @Test
    public void create_shouldReturnUUID() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());

        CurrentMatch match = matchesService.getMatch(uuid);
        assertThat(match).isNotNull();
        assertThat(match.getId()).isEqualTo(uuid);
        assertThat(match.getPlayer(Side.FIRST)).isSameAs(player);
        assertThat(match.getPlayer(Side.SECOND)).isSameAs(player1);


    }

    @Test
    public void addPoint_ShouldReturnPlayersScoreDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatchResponseDto dto = matchesService.addOnePoint(uuid, player.getName());

        assertThat(dto.getFirstPlayer().getName()).isSameAs(player.getName());


    }

    @Test
    public void setPlayerScoreValues_ShouldReturnPlayersScoreDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        CurrentMatch activeMatch = matchesService.createActiveMatch(player, player1);
        Side side = activeMatch.getSideOfName(player.getName());
        matchesService.buildPlayerScore(activeMatch, side);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);
        Side sideOfName = match.getSideOfName(player.getName());

        CurrentMatchResponseDto dto = matchesService.addOnePoint(uuid, player.getName());
        Point points = match.getTennisMatch().getSetScore().getPoint(sideOfName);

        assertThat(dto.getFirstPlayer().getName()).isEqualTo(player.getName());
        assertThat(dto.getFirstPlayer().getPoints()).isEqualTo(points.getDisplay());


    }


    @Test
    public void buildPlayerScore_ShouldReturnPlayerScoreDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        winSet(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);

        Point points1 = match.getTennisMatch().getSetScore().getPoint(first);
        Point points2 = match.getTennisMatch().getSetScore().getPoint(second);


        Player matchWinnerPlayer = match.winnerPlayer();

        PlayerScoreDto playerScoreDto1 = matchesService.buildPlayerScore(match, first);
        PlayerScoreDto playerScoreDto2 = matchesService.buildPlayerScore(match, second);

        Side winnerCurrentMatch = match.getSideOfName(matchWinnerPlayer.getName());
        Side winnerTennisMatch = match.getTennisMatch().winner().orElseThrow();


        assertThat(points1.getDisplay()).isEqualTo(playerScoreDto1.getPoints());
        assertThat(points2.getDisplay()).isEqualTo(playerScoreDto2.getPoints());

        assertThat(match.getTennisMatch().getSetScore().getGames().get(first)).isEqualTo(playerScoreDto1.getGames());
        assertThat(match.getTennisMatch().getSetScore().getGames().get(second)).isEqualTo(playerScoreDto2.getGames());

        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first)).isEqualTo(playerScoreDto1.getTieBreakPoints());
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second)).isEqualTo(playerScoreDto2.getTieBreakPoints());

        assertThat(match.getTennisMatch().getSetsWon().get(first)).isEqualTo(playerScoreDto1.getSets());
        assertThat(match.getTennisMatch().getSetsWon().get(second)).isEqualTo(playerScoreDto2.getSets());

        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(winnerCurrentMatch).isEqualTo(first);
        assertThat(winnerTennisMatch).isEqualTo(winnerCurrentMatch);


    }

    @Test
    public void addOnePoint_ShouldReturnExceptionWhenMatchIsFinished() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        winSet(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);


        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(match.getTennisMatch().winner()).isEqualTo(Optional.of(first));
        assertThat(match.getTennisMatch().getSetsWon())
                .containsEntry(first, 2)
                .containsEntry(second, 1);

        assertThrows(IllegalStateException.class, () -> matchesService.addOnePoint(uuid, first.name()));
    }

    @Test
    public void addOnePoint_ShouldReturnMatchResponseDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        winSet(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);


        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(match.getTennisMatch().winner()).isEqualTo(Optional.of(first));
        assertThat(match.getTennisMatch().getSetsWon())
                .containsEntry(first, 2)
                .containsEntry(second, 1);

        CurrentMatchResponseDto currentMatchResponseDto = matchesService.buildMatchResponseValues(match);

        assertThat(match.getTennisMatch().getSetScore().getPoint(first).getDisplay()).isEqualTo(currentMatchResponseDto.getFirstPlayer().getPoints());
        assertThat(match.getTennisMatch().getSetScore().getPoint(second).getDisplay()).isEqualTo(currentMatchResponseDto.getSecondPlayer().getPoints());


        assertThat(match.getTennisMatch().getSetScore().getGames().get(first)).isEqualTo(currentMatchResponseDto.getFirstPlayer().getGames());
        assertThat(match.getTennisMatch().getSetScore().getGames().get(second)).isEqualTo(currentMatchResponseDto.getSecondPlayer().getGames());

        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first)).isEqualTo(currentMatchResponseDto.getFirstPlayer().getTieBreakPoints());
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second)).isEqualTo(currentMatchResponseDto.getSecondPlayer().getTieBreakPoints());

        assertThat(match.getTennisMatch().getSetsWon().get(first)).isEqualTo(currentMatchResponseDto.getFirstPlayer().getSets());
        assertThat(match.getTennisMatch().getSetsWon().get(second)).isEqualTo(currentMatchResponseDto.getSecondPlayer().getSets());

        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(currentMatchResponseDto.getWinnerName()).isEqualTo(match.winnerPlayer().getName());

    }

    @Test
    public void addPoint_TieBreakShouldReturnPlayersScoreDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        startTieBreak(match.getTennisMatch());

        assertThat(match.getTennisMatch().getSetScore().isTieBreak()).isTrue();
        assertThat(match.getTennisMatch().getSetScore().getPoint(first)).isNull();
        assertThat(match.getTennisMatch().getSetScore().getPoint(second)).isNull();


        pointsTieBreak(match.getTennisMatch(), first, 6);
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first)).isEqualTo(6);

        pointsTieBreak(match.getTennisMatch(), second, 6);
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second)).isEqualTo(6);

        PlayerScoreDto playerScoreDto1 = matchesService.buildPlayerScore(match, first);
        PlayerScoreDto playerScoreDto2 = matchesService.buildPlayerScore(match, second);

        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second).equals(6)).isEqualTo(playerScoreDto2.getTieBreakPoints().equals(6));
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first).equals(6)).isEqualTo(playerScoreDto1.getTieBreakPoints().equals(6));


        pointsTieBreak(match.getTennisMatch(), second, 1);
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second)).isEqualTo(7);
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first).equals(7)).isEqualTo(playerScoreDto1.getTieBreakPoints().equals(7));


    }

    @Test
    public void addPoint_TieBreakShouldReturnMatchResponseDto() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        startTieBreak(match.getTennisMatch());
        winTieBreaks(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);

        CurrentMatchResponseDto currentMatchResponseDto = matchesService.buildMatchResponseValues(match);

        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(match.getTennisMatch().winner()).isEqualTo(Optional.of(first));

        assertThat(currentMatchResponseDto.getWinnerName()).isEqualTo(match.winnerPlayer().getName());

        assertThat(currentMatchResponseDto.getFirstPlayer().getPoints()).isEqualTo(match.getTennisMatch().getSetScore().getPoint(first).getDisplay());
        assertThat(currentMatchResponseDto.getSecondPlayer().getPoints()).isEqualTo(match.getTennisMatch().getSetScore().getPoint(second).getDisplay());

        assertThat(currentMatchResponseDto.getFirstPlayer().getGames()).isEqualTo(match.getTennisMatch().getSetScore().getGames().get(first));
        assertThat(currentMatchResponseDto.getSecondPlayer().getGames()).isEqualTo(match.getTennisMatch().getSetScore().getGames().get(second));

        assertThat(currentMatchResponseDto.getFirstPlayer().getTieBreakPoints()).isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(first));
        assertThat(currentMatchResponseDto.getSecondPlayer().getTieBreakPoints()).isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(second));

        assertThat(currentMatchResponseDto.getFirstPlayer().getSets()).isEqualTo(match.getTennisMatch().getSetsWon().get(first));
        assertThat(currentMatchResponseDto.getSecondPlayer().getSets()).isEqualTo(match.getTennisMatch().getSetsWon().get(second));


    }

    @Test
    public void getFinishedMatchesByName_ShouldReturnMatchList() {
        Player player = new Player("Мышка Артем");
        Player player1 = new Player("Мышка Марина");

        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);

        UUID uuid = matchesService.create(player.getName(), player1.getName());
        CurrentMatch match = matchesService.getMatch(uuid);

        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());


        winSet(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);


        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(match.getTennisMatch().winner()).isEqualTo(Optional.of(first));
        assertThat(match.getTennisMatch().getSetsWon())
                .containsEntry(first, 2)
                .containsEntry(second, 1);







    }
}


