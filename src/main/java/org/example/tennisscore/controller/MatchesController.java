package org.example.tennisscore.controller;

import org.example.tennisscore.dto.match.*;
import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.service.MatchesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/matches")
public class MatchesController {

    // В @RestController статус 200 OK возвращается по умолчанию при успешном выполнении метода,
        // поэтому вешать @ResponseStatus(HttpStatus.OK) не обязательно.

    private final MatchesService matchesService;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора
    public MatchesController(MatchesService matchesService) {
        this.matchesService = matchesService;
    }

    @PostMapping() // Пустые скобки можно не писать
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedMatchResponseDto create(@RequestBody CreateMatchRequestDto requests) {
        UUID uuid = matchesService.createMatch(requests.getFirstPlayerName(), requests.getSecondPlayerName());

        // Для других эндпоинтов DTO создаётся в сервисе, а для этого в контроллере.
            // Лучше и CreatedMatchResponseDto возвращать из сервиса.
        CreatedMatchResponseDto response = new CreatedMatchResponseDto();
        response.setId(uuid);

        return response;
    }

    @PostMapping("/{uuid}/point")
    @ResponseStatus(HttpStatus.OK)

    // TODO: Использование PlayerRequestDto (который предназначен для создания игрока)
        // в теле запроса начисления очка сбивает с толку.
        // Для начисления очка логичнее иметь отдельный AddPointRequest
        // (например, с полем playerName или side), а не переиспользовать DTO другой сущности.
    public MatchScoreResponseDto addPoint(@PathVariable UUID uuid, @RequestBody PlayerRequestDto requests) {
        return matchesService.addPoint(uuid, requests.getName());
    }

    @GetMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public MatchScoreResponseDto getScore(@PathVariable UUID uuid) {
        return matchesService.getScore(uuid);

    }

    @GetMapping() // Пустые скобки можно не писать
    @ResponseStatus(HttpStatus.OK)
    public MatchesPageDto getAllFinishedMatches(@RequestParam(name = "player_name", required = false) String name,

                                                // TODO: Несогласованность нумерации страниц по умолчанию.
                                                    // Здесь defaultValue = "0", а в MatchesService.clampPage() страницы считаются с 1.
                                                @RequestParam(defaultValue = "0") int page) {
        return matchesService.getFinishedMatchesPage(name, page);

    }


}
