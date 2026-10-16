package org.example.tennisscore.dao;

import org.example.tennisscore.config.DatabaseConfig;
import org.example.tennisscore.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import static org.assertj.core.api.Assertions.assertThat;
@TestPropertySource("classpath:application-test.properties")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = DatabaseConfig.class)

public class PlayerDaoTest {

    @Autowired
    private PlayerDao playerDao;

    @Autowired
    private ApplicationContext applicationContext;

    @AfterEach
    void cleanup() {
        playerDao.findAll().forEach(player -> playerDao.delete(player.getId()));
    }

    @Test
    void check() {
        System.out.println(applicationContext.getBean(PlayerDao.class));

    }

    @Test
    void findById_shouldReturnSavedPlayer() {
        Player player = new Player("Test" + System.nanoTime());
        Player saved = playerDao.save(player);

        Player currentPlayer = playerDao.findById(saved.getId());
        assertThat(currentPlayer.getId()).isNotNull();
        assertThat(currentPlayer.getId()).isEqualTo(player.getId());
        assertThat(currentPlayer.getName()).isEqualTo(saved.getName());


    }

    @Test
    void savePlayer_shouldReturnSavedPlayer() {
        String name = "Test" + System.nanoTime();
        Player player = new Player(name);
        Player saved = playerDao.save(player);

        assertThat(saved.getId()).isEqualTo(player.getId());
        assertThat(saved.getName()).isEqualTo(name);


    }


    @Test
    void savePlayer_shouldReturnDifferentIdPlayer() {
        String name = "Test";
        Player player = new Player(name);
        Player saved = playerDao.save(player);

        assertThat(saved.getId()).isEqualTo(player.getId());
        assertThat(saved.getName()).isEqualTo(name);


    }


}
