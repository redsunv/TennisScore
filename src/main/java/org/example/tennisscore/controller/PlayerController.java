package org.example.tennisscore.controller;

import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.PlayerRequestDto;
import org.example.tennisscore.dto.PlayerResponseDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/player")
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @GetMapping("/{id}")
    public PlayerResponseDto getById(@PathVariable Long id) {
        Player player = playerService.get(id);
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

