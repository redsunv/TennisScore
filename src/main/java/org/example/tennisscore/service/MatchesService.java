package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.dto.match.CurrentMatchResponseDto;
import org.example.tennisscore.dto.match.MatchDto;
import org.example.tennisscore.dto.match.MatchDtoWithPages;
import org.example.tennisscore.dto.player.PlayerScoreDto;
import org.example.tennisscore.entity.Match;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.DuplicatePlayerNameException;
import org.example.tennisscore.exception.MatchAlreadyFinishedException;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.ValidationException;
import org.example.tennisscore.model.Point;
import org.example.tennisscore.model.SetScore;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
import org.example.tennisscore.validator.PlayerValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Service
public class MatchesService {

    private final ConcurrentHashMap<UUID, CurrentMatch> currentMatches = new ConcurrentHashMap<>();
    private final PlayerService playerService;
    private final MatchDao matchDao;
    private final PlayerValidator playerValidator;
    private static final int PAGE_SIZE = 10;

    CurrentMatch getMatch(UUID id) {
        return currentMatches.get(id);
    }


    public CurrentMatch createActiveMatch(Player firstPlayer, Player secondPlayer) {
        CurrentMatch activeMatchMatch = new CurrentMatch(firstPlayer, secondPlayer);
        currentMatches.put(activeMatchMatch.getId(), activeMatchMatch);
        return activeMatchMatch;
    }

    public UUID create(String firstName, String secondName) {
       String normalizedFirstName = playerValidator.normalizeAndValidateName(firstName);
       String normalizedSecondName = playerValidator.normalizeAndValidateName(secondName);

        if (normalizedFirstName.equals(normalizedSecondName)) {
            throw new DuplicatePlayerNameException();
        }

        Player firstPlayer = playerService.findOrCreate(normalizedFirstName);
        Player secondPlayer = playerService.findOrCreate(normalizedSecondName);

        return createActiveMatch(firstPlayer, secondPlayer).getId();
    }

    public CurrentMatchResponseDto addOnePoint(UUID id, String name) {
        if (id == null)
            throw new ValidationException();
        if (name == null || name.isBlank())
            throw new ValidationException("Имя обязательно");

        String normalizedName = playerValidator.normalizeAndValidateName(name);
        CurrentMatch currentMatch = currentMatches.get(id);

        if (currentMatch == null)
            throw new NotFoundException(id);

        TennisMatch tennisMatch = currentMatch.getTennisMatch();

        synchronized (currentMatch) {
            if (tennisMatch.isFinished()) {
                throw new MatchAlreadyFinishedException(currentMatch.winnerPlayer().getName());
            }
            Side side = currentMatch.getSideOfName(normalizedName);

            tennisMatch.addPoint(side);

            if (tennisMatch.isFinished()) {
                try {
                    savedMatch(currentMatch);
                } finally {
                    currentMatches.remove(id);
                }
            }
        }

        return buildMatchResponseValues(currentMatch);
    }

    private void savedMatch(CurrentMatch currentMatch) {
        Match match = new Match(
                currentMatch.getPlayer(Side.FIRST),
                currentMatch.getPlayer(Side.SECOND),
                currentMatch.winnerPlayer());
        matchDao.save(match);


    }

    public PlayerScoreDto buildPlayerScore(CurrentMatch currentMatch, Side side) {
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

    public CurrentMatchResponseDto buildMatchResponseValues(CurrentMatch currentMatch) {
        CurrentMatchResponseDto currentMatchResponseDto = new CurrentMatchResponseDto();

        currentMatchResponseDto.setFirstPlayer(buildPlayerScore(currentMatch, Side.FIRST));
        currentMatchResponseDto.setSecondPlayer(buildPlayerScore(currentMatch, Side.SECOND));

        if (currentMatch.getTennisMatch().isFinished()) {
            Player player = currentMatch.winnerPlayer();
            currentMatchResponseDto.setWinnerName(player.getName());

        }
        return currentMatchResponseDto;
    }

    public CurrentMatchResponseDto getCurrentScore(UUID uuid) {
        if (uuid == null) {
            throw new ValidationException();
        }
        CurrentMatch currentMatch = currentMatches.get(uuid);
        if (!currentMatches.containsKey(uuid)) {
            throw new NotFoundException(uuid);
        }
        if (currentMatch.getTennisMatch().isFinished()) {
            throw new MatchAlreadyFinishedException();
        }
        return buildMatchResponseValues(currentMatch);

    }

    public List<MatchDto> finishedMatches() {
        List<Match> matches = matchDao.findAll();
        if (matches.isEmpty()) {
            return List.of();
        }
        List<MatchDto> matchDtoList = new ArrayList<>();
        for (Match matchDto : matches) {
            matchDtoList.add(toResponseDto(matchDto));
        }
        return matchDtoList;
    }

    private MatchDto toResponseDto(Match match) {
        return new MatchDto(
                match.getPlayer1().getName(),
                match.getPlayer2().getName(),
                match.getWinner().getName());

    }

    public List<MatchDto> getFinishedMatchesByName(String name) {
        if (name == null || name.isBlank()) {
            return finishedMatches();
        }
        String normalizedName = playerValidator.normalizeAndValidateName(name);
        List<Match> matches = matchDao.findByName(normalizedName);
        if (matches.isEmpty()) {
            return List.of();
        }
        List<MatchDto> matchDtoList = new ArrayList<>();
        for (Match matchDto : matches) {
            matchDtoList.add(toResponseDto(matchDto));
        }
        return matchDtoList;
    }

    public MatchDtoWithPages matchesByName(String name, int page) {
        MatchDtoWithPages matchDtoWithPages = new MatchDtoWithPages();
        List<MatchDto> allMatches = getFinishedMatchesByName(name);

        int totalPages = (allMatches.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        int validPage = validatePage(totalPages, page);

        int fromIndex = (validPage - 1) * PAGE_SIZE;

        int toIndex = Math.min(fromIndex + PAGE_SIZE, allMatches.size());

        List<MatchDto> matchesOnPage = new ArrayList<>(allMatches.subList(fromIndex, toIndex));
        matchDtoWithPages.setTotalPages(totalPages);
        matchDtoWithPages.setCurrentPage(validPage);
        matchDtoWithPages.setMatches(matchesOnPage);

        return matchDtoWithPages;
    }

    private int validatePage(int totalPages, int page) {
        if (totalPages == 0) {
            return 1;
        }
        if (page < 1) {
            return 1;
        }
        return Math.min(page, totalPages);

    }


}

