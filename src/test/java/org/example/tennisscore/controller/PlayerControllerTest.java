package org.example.tennisscore.controller;


import org.example.tennisscore.dto.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.PlayerNotFoundException;
import org.example.tennisscore.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class PlayerControllerTest {

    @Test
    public void getById_whenPlayerExists_shouldReturnPlayerAnd200() throws Exception {
        Player player = new Player("Name");
        player.setId(1L);
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController).build();
        when(playerService.get(1L)).thenReturn(player);
        mockMvc.perform(get("/player/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Name"));


        Mockito.verify(playerService).get(1L);
    }


    @Test
    public void getById_shouldReturn404IfNotExists() throws Exception {
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController).build();
        when(playerService.get(244L)).thenThrow(new PlayerNotFoundException(244L));

        mockMvc.perform(get("/player/244"))
                .andExpect(status().isNotFound());

        Mockito.verify(playerService).get(244L);

    }

    @Test
    public void create_whenValidRequest_shouldReturn201WithPlayer() throws Exception {
        PlayerService playerService = Mockito.mock(PlayerService.class);

        PlayerController playerController = new PlayerController(playerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(playerController).build();

        Player saved = new Player("Инфаркт Миокардович");
        saved.setId(1L);
        when(playerService.create(any(PlayerRequestDto.class))).thenReturn(saved);

        mockMvc.perform(post("/player/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Инфаркт Миокардович\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Инфаркт Миокардович"));

        ArgumentCaptor<PlayerRequestDto> captor = ArgumentCaptor.forClass(PlayerRequestDto.class);
        Mockito.verify(playerService).create(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Инфаркт Миокардович");

    }


}
