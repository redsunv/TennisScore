package org.example.tennisscore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.tennisscore.dto.match.CreateMatchRequestDto;
import org.example.tennisscore.service.MatchesService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MatchesControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void create_whenValidRequest_shouldReturnUuidAnd201() throws Exception {
        UUID expectedUuid = UUID.randomUUID();

        MatchesService service = mock(MatchesService.class);
        when(service.createMatch(anyString(), anyString())).thenReturn(expectedUuid);

        MatchesController controller = new MatchesController(service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        CreateMatchRequestDto requestDto = new CreateMatchRequestDto(
                "Водка Пивасовна",
                "Котлетка Пюрешковна"
        );
        String requestJson = objectMapper.writeValueAsString(requestDto);


        mockMvc.perform(post("/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(expectedUuid.toString()));

        ArgumentCaptor<String> firstCaptor  = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> secondCaptor = ArgumentCaptor.forClass(String.class);

        verify(service).createMatch(firstCaptor.capture(), secondCaptor.capture());

        assertThat(firstCaptor.getValue()).isEqualTo("Водка Пивасовна");
        assertThat(secondCaptor.getValue()).isEqualTo("Котлетка Пюрешковна");
    }





}