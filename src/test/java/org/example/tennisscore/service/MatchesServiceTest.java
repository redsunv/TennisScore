package org.example.tennisscore.service;


import org.example.tennisscore.entity.Player;
import org.example.tennisscore.model.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class MatchesServiceTest {

    private PlayerService playerService;
    private MatchesService matchesService;


    @BeforeEach
    void setUp() {
        playerService = mock(PlayerService.class);
        matchesService = new MatchesService(playerService);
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

}
