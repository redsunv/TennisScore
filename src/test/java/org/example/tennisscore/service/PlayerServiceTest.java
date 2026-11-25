package org.example.tennisscore.service;

import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.exception.ValidationException;
import org.example.tennisscore.validator.PlayerValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


public class PlayerServiceTest {

    private PlayerDao daoMock;
    private PlayerValidator validatorMock;

    private void createMocks() {
        daoMock = Mockito.mock(PlayerDao.class);
        validatorMock = Mockito.mock(PlayerValidator.class);
    }

    @Test
    public void get_shouldReturnPlayerIfExists() {
        Player player2 = new Player("Name");
        player2.setId(1L);

        createMocks();

        when(daoMock.findById(1L)).thenReturn(player2);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        Player player = playerService.get(1L);
        assertEquals(player.getId(), 1L);
        assertEquals(player.getName(), "Name");


    }

    @Test
    public void get_shouldReturnExceptionIfNotExists() {
        createMocks();

        when(daoMock.findById(334L)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        try {
            playerService.get(334L);
            fail("Должен быть NotFoundException");
        } catch (NotFoundException e) {
            assertEquals("Игрок не найден: 334", e.getMessage());
        }
    }

    @Test
    public void delete_shouldDeleteIfExist() {
        Player player = new Player("Bob Black");
        player.setId(2L);

        createMocks();

        when(daoMock.findById(2L)).thenReturn(player);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        playerService.delete(2L);
        Mockito.verify(daoMock).delete(2L);
    }

    @Test
    public void delete_shouldReturnExceptionIfNotExists() {
        createMocks();

        when(daoMock.findById(334L)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        try {
            playerService.delete(334L);
            fail("Должен быть  PlayerNotFoundException");
        } catch (NotFoundException e) {
            assertEquals("Игрок не найден: 334", e.getMessage());
        }

    }

    @Test
    public void create_shouldNormalizeName() {
        PlayerRequestDto requestDto = new PlayerRequestDto("OleG monGol");

        createMocks();

        when(validatorMock.normalizeAndValidateName("OleG monGol")).thenReturn("Oleg Mongol");
        when(daoMock.findByName("Oleg Mongol")).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        playerService.create(requestDto);


        Mockito.verify(daoMock).save(any(Player.class));
        Mockito.verify(daoMock).findByName("Oleg Mongol");
        Mockito.verify(validatorMock).normalizeAndValidateName("OleG monGol");

    }

    @Test
    public void create_shouldThrowWhenDuplicate() {
        PlayerRequestDto requestDto = new PlayerRequestDto("Swinka PEppa");

        createMocks();
        when(validatorMock.normalizeAndValidateName("Swinka PEppa")).thenReturn("Swinka Peppa");
        when(daoMock.findByName("Swinka Peppa")).
                thenReturn(new Player("Swinka Peppa"));

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        try {
            playerService.create(requestDto);
            fail("Должен быть PlayerAlreadyExistsException");
        } catch (PlayerAlreadyExistsException e) {
            assertEquals("Игрок с именем: Swinka Peppa уже существует", e.getMessage());
        }
        Mockito.verify(daoMock, Mockito.never()).save(any(Player.class));
        Mockito.verify(daoMock).findByName("Swinka Peppa");
        Mockito.verify(validatorMock).normalizeAndValidateName(requestDto.getName());
    }

    @Test
    public void create_shouldTreatDifferentCaseAsDuplicate() {
        PlayerRequestDto requestDto = new PlayerRequestDto("иВАН");

        createMocks();
        when(validatorMock.normalizeAndValidateName("иВАН")).thenReturn("Иван");
        when(daoMock.findByName("Иван")).thenReturn(new Player("Иван"));

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        try {
            playerService.create(requestDto);
            fail("Должен быть PlayerAlreadyExistsException");
        } catch (PlayerAlreadyExistsException e) {
            assertEquals("Игрок с именем: Иван уже существует", e.getMessage());
        }

        Mockito.verify(daoMock, Mockito.never()).save(any(Player.class));
    }

    @Test
    public void create_shouldNotTouchDaoWhenValidationFails() {
        PlayerRequestDto requestDto = new PlayerRequestDto("   ");
        createMocks();

        Mockito.doThrow(new ValidationException("Имя обязательно"))
                .when(validatorMock).normalizeAndValidateName(requestDto.getName());

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> playerService.create(requestDto)
        );
        assertEquals("Имя обязательно", ex.getMessage());

        Mockito.verifyNoInteractions(daoMock);
    }

    @Test
    public void findOrCreate_shouldSaveNameIfNotExists() {
        String name = "Сиреневенькая Глазовыколупывательница";

        createMocks();

        when(validatorMock.normalizeAndValidateName(name)).thenReturn(name);
        when(daoMock.findByName(name)).thenReturn(null);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);

        playerService.findOrCreate(name);

        Mockito.verify(daoMock).save(any(Player.class));
        Mockito.verify(daoMock).findByName(name);
        Mockito.verify(validatorMock).normalizeAndValidateName(name);

    }

    @Test
    public void findOrCreate_shouldGetNameItExists() {
        createMocks();

        String name = "Swinka Peppa";
        Player existingPlayer = new Player(name);
        when(validatorMock.normalizeAndValidateName(name)).thenReturn(name);
        when(daoMock.findByName(name)).thenReturn(existingPlayer);

        PlayerService playerService = new PlayerService(daoMock, validatorMock);
        Player result = playerService.findOrCreate(name);

        assertThat(result).isSameAs(existingPlayer);
        Mockito.verify(daoMock).findByName(name);
        Mockito.verify(daoMock, Mockito.never()).save(any(Player.class));
        Mockito.verify(validatorMock).normalizeAndValidateName(name);
    }

}

