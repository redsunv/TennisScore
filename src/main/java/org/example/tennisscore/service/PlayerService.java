package org.example.tennisscore.service;

import lombok.AllArgsConstructor;
import org.example.tennisscore.dao.PlayerDao;
import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.exception.PlayerAlreadyExistsException;
import org.example.tennisscore.validator.PlayerNameValidator;
import org.springframework.stereotype.Service;

@AllArgsConstructor // Даже если сейчас у класса есть только final поля, то всё равно лучше использовать
    // максимально "узкую" аннотацию `@RequiredArgsConstructor` вместо `@AllArgsConstructor`.
    // Чтобы при добавлении новых non-final полей они автоматически не попадали в параметры конструктора.
@Service
public class PlayerService {

    // TODO: Сервис принимает DTO на вход (PlayerRequestDto) и возвращает JPA Entity на выход.
        // Сервис не должен отдавать наружу JPA Entity.

    private final PlayerDao playerDao;
    private final PlayerNameValidator playerNameValidator;


    // Можно findById
    // ID игрока не может быть null, поэтому для аргумента лучше использовать примитив long вместо обёртки.
    // При переходе на возврат Optional<Player> из DAO, этот метод станет ещё проще.
    public Player getById(Long id) {
        Player player = playerDao.findById(id);
        if (player == null) {
            throw new NotFoundException(id);
        }
        return player;
    }

    // TODO: Этот метод должен выполняться в транзакции.
    public Player create(PlayerRequestDto request) {

        // Лучше normalizedName
        String name = playerNameValidator.normalizeAndValidate(request.getName());

        Player existPlayer = playerDao.findByName(name);
        if (existPlayer != null) {
            throw new PlayerAlreadyExistsException(existPlayer.getName());
        }

        // Здесь новый игрок называется player, а в методе findOrCreate — newPlayer.
        Player player = new Player(name);

        // Если к этому моменту другой запрос создаст игрока с именем name,
            // то вызов playerDao.save(player) упадёт, хотя предыдущие проверки прошли.
        return playerDao.save(player);
    }

    // TODO: Этот метод должен выполняться в транзакции.
    public void delete(Long id) {

        // TODO: Перед удалением сущности не нужно искать её в БД —
            // это ещё один лишний запрос (в добавок к тому, что сделает метод playerDao.delete()).
        Player player = getById(id);
        playerDao.delete(player.getId());
    }

    // TODO: Этот метод должен выполняться в транзакции.
    public Player findOrCreate(String name) {

        // Здесь имя после нормализации называется normalized, а в методе create — просто name.
        // Лучше normalizedName
        String normalized = playerNameValidator.normalizeAndValidate(name);
        Player player = playerDao.findByName(normalized);
        if (player != null) {
            return player;
        }

        // Здесь новый игрок называется newPlayer, а в методе create — просто player.
        Player newPlayer = new Player(normalized);

        // Если к этому моменту другой запрос создаст игрока с именем name,
            // то вызов playerDao.save(newPlayer) упадёт, хотя предыдущие проверки прошли.
        return playerDao.save(newPlayer);
    }
}
