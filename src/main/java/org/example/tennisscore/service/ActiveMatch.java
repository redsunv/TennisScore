package org.example.tennisscore.service;


import lombok.Getter;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.MatchNotFinishedException;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;

import java.util.*;


public class ActiveMatch {
    @Getter
    private final UUID id;
    private final Map<Side, Player> players;
    @Getter
    private final TennisMatch tennisMatch = new TennisMatch();

    public Map<Side, Player> getPlayers() {
        return Collections.unmodifiableMap(players);
    }

    public ActiveMatch(Player firstPlayer, Player secondPlayer) {
        this.id = UUID.randomUUID();
        this.players = new EnumMap<>(Side.class);
        this.players.put(Side.FIRST, firstPlayer);
        this.players.put(Side.SECOND, secondPlayer);
    }

    public Player getPlayer(Side side) {
        return players.get(side);
    }

    public Side getSideOfName(String name) {
        for (Map.Entry<Side, Player> entry : players.entrySet()) {
            if (Objects.equals(entry.getValue().getName(), name)) {
                return entry.getKey();
            }
        }
        throw new NotFoundException(name);
    }

    public Player getWinnerPlayer() {
        if (tennisMatch.winner().isEmpty())
            throw new MatchNotFinishedException();

        return getPlayer(tennisMatch.winner().get());
    }


}