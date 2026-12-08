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

@AllArgsConstructor // Даже если сейчас у класса есть только final поля, то всё равно лучше использовать
    // максимально "узкую" аннотацию `@RequiredArgsConstructor` вместо `@AllArgsConstructor`.
    // Чтобы при добавлении новых non-final полей они автоматически не попадали в параметры конструктора.
@Service
public class MatchesService {

    // TODO: Класс совмещает несколько разных ответственностей:
        // - работает с текущими матчами
        // - работает с завершёнными матчами
        // - управляет хранилищем активных матчей в памяти
        // - занимается маппингом объектов
        //
        // Это нарушает принцип единой ответственности (SRP).
        // Стоит разделить эти роли на несколько более специализированных классов.

    // Код класса удобнее читать, когда вызываемые методы идут после вызывающих, а не перед ними.

    // Стоит использовать классы через их интерфейсы — Map<UUID, ActiveMatch> currentMatches = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ActiveMatch> currentMatches = new ConcurrentHashMap<>();
    private final PlayerService playerService;
    private final MatchDao matchDao;
    private final PlayerNameValidator playerNameValidator;

    // Константы объявляются первыми (пишутся в самом верху) в классе.
    // Размер страницы по умолчанию более уместно хранить в сервлете,
        // так как в идеале он должен приходить с фронтенда.
        // А сервис должен принимать это значение в качестве аргумента в методы.
    private static final int PAGE_SIZE = 10;

    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    ActiveMatch findActiveMatch(UUID id) {
        return currentMatches.get(id);
    }

    // Метод не является частью публичного контракта класса, поэтому должен быть private.
    public ActiveMatch startMatch(Player firstPlayer, Player secondPlayer) {

        // Опечатка: activeMatchMatch —> activeMatch
        ActiveMatch activeMatchMatch = new ActiveMatch(firstPlayer, secondPlayer);
        currentMatches.put(activeMatchMatch.getId(), activeMatchMatch);
        return activeMatchMatch;
    }

    // TODO: Этот метод должен выполняться в транзакции.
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

    // TODO: Валидацию стоит запускать из контроллера — как можно ближе ко входу проверяемых данных в приложение.
    public MatchScoreResponseDto addPoint(UUID id, String name) {

        // Тело блока if всегда нужно оборачивать в {}
        if (id == null)
            throw new ValidationException();

        // Тело блока if всегда нужно оборачивать в {}
        if (name == null || name.isBlank())

            // Сообщения в исключениях принято писать на английском языке.
            throw new ValidationException("Имя обязательно");

        String normalizedName = playerNameValidator.normalizeAndValidate(name);
        ActiveMatch currentMatch = currentMatches.get(id);

        // Тело блока if всегда нужно оборачивать в {}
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

                    // TODO: Даже если сохранение матча не произойдёт, он будет удалён из внутреннего хранилища.
                        // Удалять объект из currentMatches нужно ПОСЛЕ УСПЕШНОГО сохранения в БД (без finally).
                    currentMatches.remove(id);
                }
            }
        }

        return toMatchScoreResponseDto(currentMatch);
    }

    // TODO: Этот метод должен выполняться в транзакции
        // (и при этом не вызываться из этого же сервиса, чтобы избежать self-invocation).
    private void saveFinishedMatch(ActiveMatch currentMatch) {
        Match match = new Match(
                currentMatch.getPlayer(Side.FIRST),
                currentMatch.getPlayer(Side.SECOND),
                currentMatch.getWinnerPlayer());
        matchDao.save(match);


    }

    // Метод не является частью публичного контракта класса, поэтому должен быть private.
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

    // Метод не является частью публичного контракта класса, поэтому должен быть private.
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

        // Правильнее проверять if (currentMatch == null) (как в addPoint).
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

    // TODO: Этот метод должен выполняться в транзакции (readOnly = true)
    // Логику расчётов можно вынести во вспомогательные методы с понятными названиями. Это улучшит читаемость кода.
    public MatchesPageDto getFinishedMatchesPage(String name, int page) {
        String normalizedName = null;
        if (name != null && !name.isBlank()) {

            // Лучше не делать нормализацию имени при поиске.
                // Если пользователь в поиске по завершённым матчам введёт частичное имя
                // (например, "Фед" для поиска "Федерер") или пробел,
                // валидатор создания игрока может выбросить исключение валидации
                // вместо того, чтобы просто вернуть пустой список матчей.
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

        // Если totalMatches == 0, то можно не делать запрос в БД, а сразу вернуть пустой список.
        if (normalizedName == null) {
            matches = matchDao.findFinished(PAGE_SIZE, offset);
        } else {
            matches = matchDao.findFinishedByPlayerName(normalizedName, PAGE_SIZE, offset);
        }

        // Можно так:
        /*
        List<MatchDto> matchesOnPage = matches.stream()
                .map(this::toMatchDto)
                .toList();
         */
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

    // Более понятным было бы название normalizePageNumber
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

