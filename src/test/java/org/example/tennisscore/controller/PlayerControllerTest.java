package org.example.tennisscore.controller;


import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.error.GlobalExceptionHandler;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


public class PlayerControllerTest {

    @Test
    public void getById_whenPlayerExists_shouldReturnPlayerAnd200() throws Exception {
        Player player = new Player("Name");
        player.setId(1L);
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        when(playerService.getById(1L)).thenReturn(player);
        mockMvc.perform(get("/player/1"))
                .andExpect(status().isOk());


        Mockito.verify(playerService).getById(1L);
    }


    @Test
    public void getById_shouldReturn404IfNotExists() throws Exception {
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        when(playerService.getById(244L)).thenThrow(new NotFoundException(244L));

        mockMvc.perform(get("/player/244"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Игрок не найден: 244"));

        Mockito.verify(playerService).getById(244L);

    }

    @Test
    public void create_whenValidRequest_shouldReturn201WithPlayer() throws Exception {
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        Player saved = new Player("Инфаркт Миокардович");
        saved.setId(1L);
        when(playerService.create(any(PlayerRequestDto.class))).thenReturn(saved);

        mockMvc.perform(post("/player/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Инфаркт Миокардович\"}"))
                .andExpect(status().isCreated()) // Сначала статус
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Инфаркт Миокардович"));

        ArgumentCaptor<PlayerRequestDto> captor = ArgumentCaptor.forClass(PlayerRequestDto.class);
        Mockito.verify(playerService).create(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Инфаркт Миокардович");

    }

    @Test
    public void notCreate_whenConflictWithPlayer_shouldReturn409() throws Exception {
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        when(playerService.create(any(PlayerRequestDto.class)))
                .thenThrow(new PlayerAlreadyExistsException("Инфаркт Миокардович"));

        mockMvc.perform(post("/player/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Инфаркт Миокардович\"}"))
                .andExpect(status().isConflict());

        ArgumentCaptor<PlayerRequestDto> captor = ArgumentCaptor.forClass(PlayerRequestDto.class);
        Mockito.verify(playerService).create(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Инфаркт Миокардович");
    }

    @Test
    public void delete_whenPlayerIsExist_shouldDeleteAndReturn204() throws Exception {

        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        mockMvc.perform(delete("/player/1"))
                        .andExpect(status().isNoContent());

        Mockito.verify(playerService).delete(1L);
    }

    @Test
    public void notDelete_whenPlayerIsNotExist_shouldReturn404() throws Exception {

        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();


        doThrow(new NotFoundException(353L)).when(playerService).delete(353L);
        mockMvc.perform(delete("/player/353"))
                .andExpect(status().isNotFound());

        Mockito.verify(playerService).delete(353L);
    }


}
