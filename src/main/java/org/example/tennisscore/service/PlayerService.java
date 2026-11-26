package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.validator.PlayerNameValidator;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class PlayerService {
    private final PlayerDao playerDao;
    private final PlayerNameValidator playerNameValidator;


    public Player getById(Long id) {
        Player player = playerDao.findById(id);
        if (player == null) {
            throw new NotFoundException(id);
        }
        return player;
    }

    public Player create(PlayerRequestDto request) {
        String name = playerNameValidator.normalizeAndValidate(request.getName());

        Player existPlayer = playerDao.findByName(name);
        if (existPlayer != null) {
            throw new PlayerAlreadyExistsException(existPlayer.getName());
        }

        Player player = new Player(name);
        return playerDao.save(player);
    }

    public void delete(Long id) {
        Player player = getById(id);
        playerDao.delete(player.getId());
    }

    public Player findOrCreate(String name) {
        String normalized = playerNameValidator.normalizeAndValidate(name);
        Player player = playerDao.findByName(normalized);
        if (player != null) {
            return player;
        }

        Player newPlayer = new Player(normalized);
        return playerDao.save(newPlayer);
    }
}
