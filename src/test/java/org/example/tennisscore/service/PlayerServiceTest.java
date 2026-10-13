package org.example.tennisscore.service;

import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.PlayerNotFoundException;
import org.example.tennisscore.validator.PlayerValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class PlayerServiceTest {

    @Test
    public void get_shouldReturnPlayerIfExists() {
        Player player2 = new Player("Name");
        player2.setId(1L);

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        Mockito.when(daoMock.findById(1L)).thenReturn(player2);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        Player player = playerService.get(1L);
        assertEquals(player.getId(),1L);
        assertEquals(player.getName(),"h");


    }

    @Test
    public void get_shouldReturnExceptionIfNotExists() {
        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        Mockito.when(daoMock.findById(334L)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        try {
            playerService.get(334L);
            fail("Должен быть  PlayerNotFoundException");
        } catch (PlayerNotFoundException e) {
            assertEquals("Игрок не найден: 334", e.getMessage());
        }
    }

    @Test
    public void delete_shouldDeleteIfExist() {
        Player player = new Player("Bob Black");
        player.setId(2L);

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        Mockito.when(daoMock.findById(2L)).thenReturn(player);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        playerService.delete(2L);
        Mockito.verify(daoMock).delete(2L);
    }
    @Test
    public void delete_shouldReturnExceptionIfNotExists() {
        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        Mockito.when(daoMock.findById(334L)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        try {
            playerService.delete(334L);
            fail("Должен быть  PlayerNotFoundException");
        } catch (PlayerNotFoundException e) {
            assertEquals("Игрок не найден: 334", e.getMessage());
        }

    }
}

