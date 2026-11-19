package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.MatchDao;
import org.example.tennisscore.dto.match.CurrentMatchResponseDto;
import org.example.tennisscore.dto.match.MatchDto;
import org.example.tennisscore.dto.match.MatchDtoWithPages;
import org.example.tennisscore.dto.player.PlayerScoreDto;
import org.example.tennisscore.entity.Match;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.model.Point;
import org.example.tennisscore.model.SetScore;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;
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
        Player firstPlayer = playerService.findOrCreate(firstName);
        Player secondPlayer = playerService.findOrCreate(secondName);

        if (firstPlayer.getName().equals(secondPlayer.getName())) {
            throw new IllegalArgumentException("Имена игроков не могут совпадать");
        }
        return createActiveMatch(firstPlayer, secondPlayer).getId();
    }

    public CurrentMatchResponseDto addOnePoint(UUID id, String name) {
        if (id == null)
            throw new IllegalArgumentException("id не может быть null");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Имя не может быть пустым");

        CurrentMatch currentMatch = currentMatches.get(id);
        if (currentMatch == null)
            throw new IllegalArgumentException("Матч не найден: " + id);

        TennisMatch tennisMatch = currentMatch.getTennisMatch();

        synchronized (currentMatch) {
            if (tennisMatch.isFinished()) {
                throw new IllegalStateException("Матч завершен, победитель:" + currentMatch.winnerPlayer().getName());
            }
            Side side = currentMatch.getSideOfName(name);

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
            throw new IllegalStateException("Поле не может быть пустым");
        }
        CurrentMatch currentMatch = currentMatches.get(uuid);
        if (!currentMatches.containsKey(uuid)) {
            throw new IllegalStateException("Матч не найден" + uuid);
        }
        if (currentMatch.getTennisMatch().isFinished()) {
            throw new IllegalStateException("Игра уже завершена");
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
        String normalizeName = normalizeAndValidateName(name);

        List<Match> matches = matchDao.findByName(normalizeName);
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
        if (page < 1){
            return 1;
        }
        return Math.min(page, totalPages);

    }


    private void validateName(String name) {

        if (name.length() < 2 || name.length() > 50) {
            throw new IllegalArgumentException("Имя от 2 до 50 символов");
        }

        boolean onlyLetters = name.matches("^[A-Za-zА-Яа-яЁё\\s-]+$");

        if (!onlyLetters) {
            throw new IllegalArgumentException(
                    "Имя может содержать только буквы, пробел и дефис");
        }


    }

    private String normalizeAndValidateName(String name) {
        validateName(name);
        String[] parts = name.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty())
                continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1));
        }
        return sb.toString();
    }
}

