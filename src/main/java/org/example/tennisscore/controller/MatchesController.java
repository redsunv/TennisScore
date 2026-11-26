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

    private final MatchesService matchesService;

    public MatchesController(MatchesService matchesService) {
        this.matchesService = matchesService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedMatchResponseDto create(@RequestBody CreateMatchRequestDto requests) {
        UUID uuid = matchesService.createMatch(requests.getFirstPlayerName(), requests.getSecondPlayerName());

        CreatedMatchResponseDto response = new CreatedMatchResponseDto();
        response.setId(uuid);

        return response;
    }

    @PostMapping("/{uuid}/point")
    @ResponseStatus(HttpStatus.OK)
    public MatchScoreResponseDto addPoint(@PathVariable UUID uuid, @RequestBody PlayerRequestDto requests) {
        return matchesService.addPoint(uuid, requests.getName());
    }

    @GetMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public MatchScoreResponseDto getScore(@PathVariable UUID uuid) {
        return matchesService.getScore(uuid);

    }

    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public MatchesPageDto getAllFinishedMatches(@RequestParam(name = "player_name", required = false) String name,
                                                @RequestParam(defaultValue = "0") int page) {
        return matchesService.getFinishedMatchesPage(name, page);

    }


}
