package org.example.tennisscore.controller;

import org.example.tennisscore.dto.match.UUIDMatchResponseDto;
import org.example.tennisscore.dto.match.CreateMatchRequestDto;
import org.example.tennisscore.service.MatchesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/matches")
public class MatchesController {

   private final MatchesService matchesService;

    public MatchesController(MatchesService matchesService) {
        this.matchesService = matchesService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public UUIDMatchResponseDto create(@RequestBody CreateMatchRequestDto requests) {

        return new UUIDMatchResponseDto();
    }



}
