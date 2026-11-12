package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.entity.Player;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Service
public class MatchesService {

    private final ConcurrentHashMap<UUID, CurrentMatch> currentMatches = new ConcurrentHashMap<>();
    private final PlayerService playerService;

    CurrentMatch getMatch(UUID id) {
        return currentMatches.get(id);
    }

    public CurrentMatch createActiveMatch(Player firstPlayer, Player secondPlayer) {
        CurrentMatch activeMatchMatch = new CurrentMatch(firstPlayer, secondPlayer);
        currentMatches.put(activeMatchMatch.getId(), activeMatchMatch);
        return activeMatchMatch;
    }

    public UUID create(String firstName, String secondName) {
        Player firstPlayer = playerService.findOrCreate(firstName);
        Player secondPlayer = playerService.findOrCreate(secondName);

        return createActiveMatch(firstPlayer, secondPlayer).getId();
    }


}
