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


    private final PlayerService playerService;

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

