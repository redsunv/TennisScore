package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.entity.Player;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Service
public class MatchesService {

    private final ConcurrentHashMap<UUID, CurrentMatch> currentMatches = new ConcurrentHashMap<>();
    private final PlayerService playerService;
    private final MatchDao matchDao;



    public CurrentMatch createActiveMatch(Player firstName, Player secondName) {
        CurrentMatch activeMatchMatch = new CurrentMatch(firstName, secondName);
        currentMatches.put(activeMatchMatch.getId(), activeMatchMatch);

        return activeMatchMatch;
    }




}
