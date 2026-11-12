package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.player.PlayerRequestDto;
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
       String name = normalizeAndValidateName(request.getName());

        Player existPlayer = playerDao.findByName(name);
        if (existPlayer != null) {
            throw new PlayerAlreadyExistsException(existPlayer.getName());
        }

        Player player = new Player(name);
        return playerDao.save(player);
    }

    public void delete(Long id) {
        Player player = get(id);
        playerDao.delete(player.getId());
    }

    public Player findOrCreate(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        String normalizedName = normalizeAndValidateName(name);

        Player player =
                playerDao.findByName(normalizedName);
        if (player != null) {
            return player;
        }

        Player newPlayer = new Player(normalizedName);
        return playerDao.save(newPlayer);

    }

    private String normalizeAndValidateName(String name) {
        playerValidator.validateName(name);
        String[] parts = name.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1));
        }
        return sb.toString();
    }


}
