package org.example.tennisscore.dao;


import org.example.tennisscore.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlayerDao {


    private final SessionFactory sessionFactory;

    public PlayerDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Player findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(Player.class, id);

        }
    }
    public Player findByName(String name) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "FROM Player WHERE name = :name", Player.class)
                    .setParameter("name", name)
                    .uniqueResult();

        }
    }

    public Player save(Player player) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(player);
                transaction.commit();
                return player;
            } catch (Exception e) {
                transaction.rollback();
                throw e;
            }

        }

    }
    public List<Player> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Player", Player.class).list();
        }

    }
    public void delete(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
               Player player = session.find(Player.class, id);
                if (player != null) {
                    session.remove(player);
                }
                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                throw e;
            }
    }
}


}






