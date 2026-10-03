package org.example.tennisscore.controller;

import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.PlayerRequestDto;
import org.example.tennisscore.dto.PlayerResponseDto;
import org.example.tennisscore.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/player")
public class PlayerController {

    @Autowired
    private PlayerDao playerDao;

    @GetMapping("/{id}")
    public PlayerResponseDto getById(@PathVariable Long id) {
        Player player = playerDao.findById(id);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found: " + id);
        }

        return new PlayerResponseDto(player.getId(), player.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponseDto create(@RequestBody PlayerRequestDto request) {
        Player player = new Player(request.getName());
        Player newPlayer = playerDao.save(player);
        return new PlayerResponseDto(newPlayer.getId(), newPlayer.getName());
    }
}
