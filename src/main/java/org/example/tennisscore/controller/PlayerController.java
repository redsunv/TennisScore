package org.example.tennisscore.controller;


import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.dto.player.PlayerResponseDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.service.PlayerService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;




@RestController
@RequestMapping("/player")
public class PlayerController {

    // В REST API имена ресурсов принято писать во множественном числе: @RequestMapping("/players"), а не /player.

    // Этот контроллер не используется в работе приложения.
        // Код, не предназначенный для работы приложения, стоит удалять перед коммитом.

    // TODO: Контроллер работает с JPA Entity.
        // Это нарушает границы между слоями приложения и Принцип разделения ответственности
        // (см. файл "separation-of-concerns-principle.md" в этом же пакете)
        // Контроллер не должен работать с JPA Entity.
        // Вместо этого он должен "общаться" с другими слоями через DTO.

    // Маппинг Player —> PlayerResponseDto дублируется в двух методах.
        // В текущей реализации его стоило вынести в отдельный класс-маппер
        // (или хотя бы в приватный метод toResponseDto).

    private final PlayerService playerService;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора
    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/{id}")
    public PlayerResponseDto getById(@PathVariable Long id) {
        Player player = playerService.getById(id);
        return new PlayerResponseDto(player.getId(), player.getName());
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponseDto create(@RequestBody PlayerRequestDto request) {
        Player newPlayer = playerService.create(request);
        return new PlayerResponseDto(newPlayer.getId(), newPlayer.getName());
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        playerService.delete(id);


    }


}

