package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.dto.match.MatchScoreResponseDto;
import org.example.tennisscore.dto.match.MatchDto;
import org.example.tennisscore.dto.match.MatchesPageDto;
import org.example.tennisscore.dto.player.PlayerScoreDto;
import org.example.tennisscore.entity.Match;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.SamePlayerNamesException;
import org.example.tennisscore.exception.MatchAlreadyFinishedException;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.ValidationException;
import org.example.tennisscore.model.Point;
import org.example.tennisscore.model.SetScore;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
import org.example.tennisscore.validator.PlayerNameValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Service
public class MatchesService {

    private final ConcurrentHashMap<UUID, ActiveMatch> currentMatches = new ConcurrentHashMap<>();
    private final PlayerService playerService;
    private final MatchDao matchDao;
    private final PlayerNameValidator playerNameValidator;
    private static final int PAGE_SIZE = 10;

    ActiveMatch findActiveMatch(UUID id) {
        return currentMatches.get(id);
    }


    public ActiveMatch startMatch(Player firstPlayer, Player secondPlayer) {
        ActiveMatch activeMatchMatch = new ActiveMatch(firstPlayer, secondPlayer);
        currentMatches.put(activeMatchMatch.getId(), activeMatchMatch);
        return activeMatchMatch;
    }

    public UUID createMatch(String firstName, String secondName) {
        String normalizedFirstName = playerNameValidator.normalizeAndValidate(firstName);
        String normalizedSecondName = playerNameValidator.normalizeAndValidate(secondName);

        if (normalizedFirstName.equals(normalizedSecondName)) {
            throw new SamePlayerNamesException();
        }

        Player firstPlayer = playerService.findOrCreate(normalizedFirstName);
        Player secondPlayer = playerService.findOrCreate(normalizedSecondName);

        return startMatch(firstPlayer, secondPlayer).getId();
    }

    public MatchScoreResponseDto addPoint(UUID id, String name) {
        if (id == null)
            throw new ValidationException();
        if (name == null || name.isBlank())
            throw new ValidationException("Имя обязательно");

        String normalizedName = playerNameValidator.normalizeAndValidate(name);
        ActiveMatch currentMatch = currentMatches.get(id);

        if (currentMatch == null)
            throw new NotFoundException(id);

        TennisMatch tennisMatch = currentMatch.getTennisMatch();

        synchronized (currentMatch) {
            if (tennisMatch.isFinished()) {
                throw new MatchAlreadyFinishedException(currentMatch.getWinnerPlayer().getName());
            }
            Side side = currentMatch.getSideOfName(normalizedName);

            tennisMatch.addPoint(side);

            if (tennisMatch.isFinished()) {
                try {
                    saveFinishedMatch(currentMatch);
                } finally {
                    currentMatches.remove(id);
                }
            }
        }

        return toMatchScoreResponseDto(currentMatch);
    }

    private void saveFinishedMatch(ActiveMatch currentMatch) {
        Match match = new Match(
                currentMatch.getPlayer(Side.FIRST),
                currentMatch.getPlayer(Side.SECOND),
                currentMatch.getWinnerPlayer());
        matchDao.save(match);


    }

    public PlayerScoreDto toPlayerScoreDto(ActiveMatch currentMatch, Side side) {
        PlayerScoreDto dto = new PlayerScoreDto();

        dto.setName(currentMatch.getPlayer(side).getName());

        TennisMatch tennisMatch = currentMatch.getTennisMatch();
        SetScore setScore = tennisMatch.getSetScore();

        Point point = setScore.getPoint(side);
        if (point != null) {
            dto.setPoints(point.getDisplay());
        }

        dto.setTieBreakPoints(setScore.getTieBreakPoint(side));

        dto.setGames(setScore.getGames().get(side));
        dto.setSets(tennisMatch.getSetsWon(side));


        return dto;
    }

    public MatchScoreResponseDto toMatchScoreResponseDto(ActiveMatch currentMatch) {
        MatchScoreResponseDto currentMatchResponseDto = new MatchScoreResponseDto();

        currentMatchResponseDto.setFirstPlayer(toPlayerScoreDto(currentMatch, Side.FIRST));
        currentMatchResponseDto.setSecondPlayer(toPlayerScoreDto(currentMatch, Side.SECOND));

        if (currentMatch.getTennisMatch().isFinished()) {
            Player player = currentMatch.getWinnerPlayer();
            currentMatchResponseDto.setWinnerName(player.getName());

        }
        return currentMatchResponseDto;
    }

    public MatchScoreResponseDto getScore(UUID uuid) {
        if (uuid == null) {
            throw new ValidationException();
        }
        ActiveMatch currentMatch = currentMatches.get(uuid);
        if (!currentMatches.containsKey(uuid)) {
            throw new NotFoundException(uuid);
        }
        if (currentMatch.getTennisMatch().isFinished()) {
            throw new MatchAlreadyFinishedException();
        }
        return toMatchScoreResponseDto(currentMatch);

    }


    private MatchDto toMatchDto(Match match) {
        return new MatchDto(
                match.getPlayer1().getName(),
                match.getPlayer2().getName(),
                match.getWinner().getName());

    }


    public MatchesPageDto getFinishedMatchesPage(String name, int page) {
        String normalizedName = null;
        if (name != null && !name.isBlank()) {
            normalizedName = playerNameValidator.normalizeAndValidate(name);
        }

        long totalMatches;
        if (normalizedName == null) {
            totalMatches = matchDao.countFinished();
        } else {
            totalMatches = matchDao.countFinishedByPlayerName(normalizedName);
        }

        int totalPages = (int) ((totalMatches + PAGE_SIZE - 1) / PAGE_SIZE);
        int validPage = clampPage(totalPages, page);

        int offset = (validPage - 1) * PAGE_SIZE;

        List<Match> matches;
        if (normalizedName == null) {
            matches = matchDao.findFinished(PAGE_SIZE, offset);
        } else {
            matches = matchDao.findFinishedByPlayerName(normalizedName, PAGE_SIZE, offset);
        }
        List<MatchDto> matchesOnPage = new ArrayList<>();
        for (Match match : matches) {
            matchesOnPage.add(toMatchDto(match));
        }

        MatchesPageDto matchesPageDto = new MatchesPageDto();
        matchesPageDto.setTotalPages(totalPages);
        matchesPageDto.setCurrentPage(validPage);
        matchesPageDto.setMatches(matchesOnPage);

        return matchesPageDto;
    }

    private int clampPage(int totalPages, int page) {
        if (totalPages == 0) {
            return 1;
        }
        if (page < 1) {
            return 1;
        }
        return Math.min(page, totalPages);

    }


}

