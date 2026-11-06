package org.example.tennisscore.service;

import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.exception.PlayerNotFoundException;
import org.example.tennisscore.validator.PlayerValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


public class PlayerServiceTest {

    @Test
    public void get_shouldReturnPlayerIfExists() {
        Player player2 = new Player("Name");
        player2.setId(1L);

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findById(1L)).thenReturn(player2);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        Player player = playerService.get(1L);
        assertEquals(player.getId(), 1L);
        assertEquals(player.getName(), "Name");


    }

    @Test
    public void get_shouldReturnExceptionIfNotExists() {
        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findById(334L)).thenReturn(null);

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

        when(daoMock.findById(2L)).thenReturn(player);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        playerService.delete(2L);
        Mockito.verify(daoMock).delete(2L);
    }

    @Test
    public void delete_shouldReturnExceptionIfNotExists() {
        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findById(334L)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        try {
            playerService.delete(334L);
            fail("Должен быть  PlayerNotFoundException");
        } catch (PlayerNotFoundException e) {
            assertEquals("Игрок не найден: 334", e.getMessage());
        }

    }

    @Test
    public void create_shouldNormalizeName() {
        PlayerRequestDto requestDto = new PlayerRequestDto("OleG monGol");

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findByName("Oleg Mongol")).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        playerService.create(requestDto);


        Mockito.verify(daoMock).save(any(Player.class));
        Mockito.verify(daoMock).findByName("Oleg Mongol");
        Mockito.verify(validatorMock).validateName(requestDto);

    }

    @Test
    public void create_shouldThrowWhenDuplicate() {
        PlayerRequestDto requestDto = new PlayerRequestDto("Swinka PEppa");

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findByName("Swinka Peppa")).
                thenReturn(new Player("Swinka Peppa"));

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        try {
            playerService.create(requestDto);
            fail("Должен быть PlayerAlreadyExistsException");
        } catch (PlayerAlreadyExistsException e) {
            assertEquals("Игрок с таким именем уже существует: Swinka Peppa", e.getMessage());
        }
        Mockito.verify(daoMock, Mockito.never()).save(any(Player.class));
        Mockito.verify(daoMock).findByName("Swinka Peppa");
        Mockito.verify(validatorMock).validateName(requestDto);
    }

    @Test
    public void create_shouldTreatDifferentCaseAsDuplicate() {
        PlayerRequestDto requestDto = new PlayerRequestDto("иВАН");

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        when(daoMock.findByName("Иван")).thenReturn(new Player("Иван"));

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        try {
            playerService.create(requestDto);
            fail("Должен быть PlayerAlreadyExistsException");
        } catch (PlayerAlreadyExistsException e) {
            assertEquals("Игрок с таким именем уже существует: Иван", e.getMessage());
        }

        Mockito.verify(daoMock, Mockito.never()).save(any(Player.class));
    }
    @Test
    public void create_shouldNotTouchDaoWhenValidationFails() {
        PlayerRequestDto requestDto = new PlayerRequestDto("   ");

        PlayerDao daoMock = Mockito.mock(PlayerDao.class);
        PlayerValidator validatorMock = Mockito.mock(PlayerValidator.class);

        Mockito.doThrow(new IllegalArgumentException("Имя обязательно"))
                .when(validatorMock).validateName(requestDto);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        try {
            playerService.create(requestDto);
            fail("Должен быть IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("Имя обязательно", e.getMessage());
        }
        Mockito.verifyNoInteractions(daoMock);
    }

}

