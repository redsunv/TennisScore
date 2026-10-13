package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.exception.PlayerNotFoundException;
import org.example.tennisscore.validator.PlayerValidator;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class PlayerService {
    private final PlayerDao playerDao;
    private final PlayerValidator playerValidator;

    public Player get(Long id) {
        Player player = playerDao.findById(id);
        if (player == null) {
            throw new PlayerNotFoundException(id);
        }
        return player;
    }

    public Player create(PlayerRequestDto request) {
        playerValidator.validateName(request);

        String name = normalizeName(request.getName());

        Player existPlayer = playerDao.findByName(name);
        if (existPlayer != null) {
            throw new PlayerAlreadyExistsException(existPlayer.getName());
        }

        Player player = new Player(name);
        return playerDao.save(player);
    }

public void delete (Long id){
    Player player = get(id);
    playerDao.delete(player.getId());
}



    private String normalizeName(String name) {
        String trimmed = name.trim();
        String lower = trimmed.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }


}
