package org.example.tennisscore.controller;


import org.example.tennisscore.dto.match.CreateMatchRequestDto;
import org.example.tennisscore.service.MatchesService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;



public class MatchesControllerTest {


    @Test
    public void create_whenPlayerExists_shouldReturnUUIDAnd200() throws Exception {
        CreateMatchRequestDto requestDto = new CreateMatchRequestDto("Водка Пивасовна", "Котлетка Пюрешковна");

        MatchesService matchesService = Mockito.mock(MatchesService.class);
        MatchesController matchesController = new MatchesController(matchesService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(matchesController).build();



    }
}
