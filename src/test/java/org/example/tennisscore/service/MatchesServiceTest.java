package org.example.tennisscore.service;

import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.dto.match.CurrentMatchResponseDto;
import org.example.tennisscore.dto.match.MatchDto;
import org.example.tennisscore.dto.player.PlayerScoreDto;
import org.example.tennisscore.entity.Match;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.MatchAlreadyFinishedException;
import org.example.tennisscore.model.Point;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
import org.example.tennisscore.validator.PlayerValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class MatchesServiceTest {

    private PlayerService playerService;
    private PlayerValidator playerValidator;
    private MatchDao matchDao;
    private MatchesService matchesService;

    private Player player;
    private Player player1;

    @BeforeEach
    void setUp() {
        playerService = mock(PlayerService.class);
        matchDao = Mockito.mock(MatchDao.class);
        playerValidator = Mockito.mock(PlayerValidator.class);
        matchesService = new MatchesService(playerService, matchDao, playerValidator);

        player = new Player("Мышка Артем");
        player1 = new Player("Мышка Марина");

        when(playerValidator.normalizeAndValidateName("Мышка Артем")).thenReturn("Мышка Артем");
        when(playerValidator.normalizeAndValidateName("Мышка Марина")).thenReturn("Мышка Марина");
        when(playerService.findOrCreate("Мышка Артем")).thenReturn(player);
        when(playerService.findOrCreate("Мышка Марина")).thenReturn(player1);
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

    private CurrentMatch createMatch() {
        UUID uuid = matchesService.create(player.getName(), player1.getName());
        return matchesService.getMatch(uuid);
    }

    private String displayOf(Point point) {
        return point == null ? null : point.getDisplay();
    }

    @Test
    public void createActiveMatch_shouldReturnActiveMatch() {
        CurrentMatch match = matchesService.createActiveMatch(player, player1);

        assertThat(match).isNotNull();
        assertThat(match.getId()).isNotNull();
        assertThat(match.getPlayer(Side.FIRST)).isSameAs(player);
        assertThat(match.getPlayer(Side.SECOND)).isSameAs(player1);
    }

    @Test
    public void create_shouldReturnUUID() {
        UUID uuid = matchesService.create(player.getName(), player1.getName());

        CurrentMatch match = matchesService.getMatch(uuid);
        assertThat(match).isNotNull();
        assertThat(match.getId()).isEqualTo(uuid);
        assertThat(match.getPlayer(Side.FIRST)).isSameAs(player);
        assertThat(match.getPlayer(Side.SECOND)).isSameAs(player1);
    }

    @Test
    public void addPoint_ShouldReturnPlayersScoreDto() {
        CurrentMatch match = createMatch();
        Side first = match.getSideOfName(player.getName());

        CurrentMatchResponseDto dto = matchesService.addOnePoint(match.getId(), player.getName());

        assertThat(dto.getFirstPlayer().getName()).isEqualTo(player.getName());
        assertThat(dto.getFirstPlayer().getPoints())
                .isEqualTo(displayOf(match.getTennisMatch().getSetScore().getPoint(first)));
    }

    @Test
    public void buildPlayerScore_ShouldReturnPlayerScoreDto() {
        CurrentMatch match = createMatch();
        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());

        winSet(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);

        PlayerScoreDto dto1 = matchesService.buildPlayerScore(match, first);
        PlayerScoreDto dto2 = matchesService.buildPlayerScore(match, second);

        assertThat(displayOf(match.getTennisMatch().getSetScore().getPoint(first)))
                .isEqualTo(dto1.getPoints());
        assertThat(displayOf(match.getTennisMatch().getSetScore().getPoint(second)))
                .isEqualTo(dto2.getPoints());

        assertThat(match.getTennisMatch().getSetScore().getGames().get(first))
                .isEqualTo(dto1.getGames());
        assertThat(match.getTennisMatch().getSetScore().getGames().get(second))
                .isEqualTo(dto2.getGames());

        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(first))
                .isEqualTo(dto1.getTieBreakPoints());
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second))
                .isEqualTo(dto2.getTieBreakPoints());

        assertThat(match.getTennisMatch().getSetsWon().get(first))
                .isEqualTo(dto1.getSets());
        assertThat(match.getTennisMatch().getSetsWon().get(second))
                .isEqualTo(dto2.getSets());

        assertThat(match.getTennisMatch().isFinished()).isTrue();

        Side winnerCurrentMatch = match.getSideOfName(match.winnerPlayer().getName());
        Side winnerTennisMatch = match.getTennisMatch().winner().orElseThrow();
        assertThat(winnerTennisMatch).isEqualTo(winnerCurrentMatch);
        assertThat(winnerCurrentMatch).isEqualTo(first);
    }

    @Test
    public void addOnePoint_ShouldReturnExceptionWhenMatchIsFinished() {
        CurrentMatch match = createMatch();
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

        assertThrows(MatchAlreadyFinishedException.class,
                () -> matchesService.addOnePoint(match.getId(), player.getName()));
    }

    @Test
    public void addOnePoint_ShouldReturnMatchResponseDto() {
        CurrentMatch match = createMatch();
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

        CurrentMatchResponseDto dto = matchesService.buildMatchResponseValues(match);

        assertThat(dto.getFirstPlayer().getPoints())
                .isEqualTo(displayOf(match.getTennisMatch().getSetScore().getPoint(first)));
        assertThat(dto.getSecondPlayer().getPoints())
                .isEqualTo(displayOf(match.getTennisMatch().getSetScore().getPoint(second)));

        assertThat(dto.getFirstPlayer().getGames())
                .isEqualTo(match.getTennisMatch().getSetScore().getGames().get(first));
        assertThat(dto.getSecondPlayer().getGames())
                .isEqualTo(match.getTennisMatch().getSetScore().getGames().get(second));

        assertThat(dto.getFirstPlayer().getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(first));
        assertThat(dto.getSecondPlayer().getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(second));

        assertThat(dto.getFirstPlayer().getSets())
                .isEqualTo(match.getTennisMatch().getSetsWon().get(first));
        assertThat(dto.getSecondPlayer().getSets())
                .isEqualTo(match.getTennisMatch().getSetsWon().get(second));

        assertThat(dto.getWinnerName()).isEqualTo(match.winnerPlayer().getName());
    }

    @Test
    public void addPoint_TieBreakShouldReturnPlayersScoreDto() {
        CurrentMatch match = createMatch();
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

        PlayerScoreDto dto1 = matchesService.buildPlayerScore(match, first);
        PlayerScoreDto dto2 = matchesService.buildPlayerScore(match, second);

        assertThat(dto2.getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(second));
        assertThat(dto1.getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(first));

        pointsTieBreak(match.getTennisMatch(), second, 1);
        assertThat(match.getTennisMatch().getSetScore().getTieBreakPoint(second)).isEqualTo(7);

        PlayerScoreDto dto2After = matchesService.buildPlayerScore(match, second);
        assertThat(dto2After.getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(second));
    }

    @Test
    public void addPoint_TieBreakShouldReturnMatchResponseDto() {
        CurrentMatch match = createMatch();
        Side first = match.getSideOfName(player.getName());
        Side second = match.getSideOfName(player1.getName());

        startTieBreak(match.getTennisMatch());
        winTieBreaks(match.getTennisMatch(), first);
        winSet(match.getTennisMatch(), second);
        winSet(match.getTennisMatch(), first);

        CurrentMatchResponseDto dto = matchesService.buildMatchResponseValues(match);

        assertThat(match.getTennisMatch().isFinished()).isTrue();
        assertThat(match.getTennisMatch().winner()).isEqualTo(Optional.of(first));
        assertThat(dto.getWinnerName()).isEqualTo(match.winnerPlayer().getName());

        assertThat(dto.getFirstPlayer().getPoints())
                .isEqualTo(displayOf(match.getTennisMatch().getSetScore().getPoint(first)));
        assertThat(dto.getSecondPlayer().getPoints())
                .isEqualTo(displayOf(match.getTennisMatch().getSetScore().getPoint(second)));

        assertThat(dto.getFirstPlayer().getGames())
                .isEqualTo(match.getTennisMatch().getSetScore().getGames().get(first));
        assertThat(dto.getSecondPlayer().getGames())
                .isEqualTo(match.getTennisMatch().getSetScore().getGames().get(second));

        assertThat(dto.getFirstPlayer().getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(first));
        assertThat(dto.getSecondPlayer().getTieBreakPoints())
                .isEqualTo(match.getTennisMatch().getSetScore().getTieBreakPoint(second));

        assertThat(dto.getFirstPlayer().getSets())
                .isEqualTo(match.getTennisMatch().getSetsWon().get(first));
        assertThat(dto.getSecondPlayer().getSets())
                .isEqualTo(match.getTennisMatch().getSetsWon().get(second));
    }

    @Test
    public void getFinishedMatchesByName_shouldReturnMatchList() {
        when(matchDao.findByName("Мышка Артем")).thenReturn(List.of(
                new Match(player, player1, player)
        ));

        List<MatchDto> result = matchesService.getFinishedMatchesByName("Мышка Артем");

        assertThat(result).hasSize(1);
        MatchDto dto = result.get(0);
        assertThat(dto.getFirstPlayerName()).isEqualTo("Мышка Артем");
        assertThat(dto.getSecondPlayerName()).isEqualTo("Мышка Марина");
        assertThat(dto.getWinnerName()).isEqualTo("Мышка Артем");
    }

    @Test
    public void getFinishedMatchesByName_shouldReturnEmptyListWhenNoMatches() {
        when(matchDao.findByName("Мышка Артем")).thenReturn(List.of());

        List<MatchDto> result = matchesService.getFinishedMatchesByName("Мышка Артем");

        assertThat(result).isEmpty();
    }

    @Test
    public void getFinishedMatchesByName_shouldReturnAllWhenNameBlank() {
        when(matchDao.findAll()).thenReturn(List.of(
                new Match(new Player("A"), new Player("B"), new Player("A"))
        ));

        List<MatchDto> result = matchesService.getFinishedMatchesByName("   ");

        assertThat(result).hasSize(1);
        verify(matchDao).findAll();
    }
}