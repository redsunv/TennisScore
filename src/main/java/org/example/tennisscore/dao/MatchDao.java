package org.example.tennisscore.dao;

import org.example.tennisscore.dto.match.MatchResponseDto;
import org.example.tennisscore.entity.Match;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MatchDao {
    private final SessionFactory sessionFactory;

    public MatchDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public MatchResponseDto save(Match match) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(match);
                MatchResponseDto matchResponseDto = new MatchResponseDto(
                        match.getId(),
                        match.getPlayer1().getName(),
                        match.getPlayer2().getName(),
                        match.getWinner().getName());
                transaction.commit();
                return matchResponseDto;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                    } catch (RuntimeException rb) {
                        e.addSuppressed(rb);
                    }
                }
                throw e;
            }
        }

    }




    public long countFinished() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "SELECT COUNT(*) FROM Match ",
                            Long.class)
                    .getSingleResult();
        }
    }

    public long countFinishedByPlayerName(String name) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "SELECT COUNT(*) FROM Match m " +
                                    "WHERE (m.player1.name = :name OR m.player2.name = :name)",
                            Long.class)
                    .setParameter("name", name)
                    .getSingleResult();
        }
    }
    public  List<Match>  findFinished(int limit, int offset) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "FROM Match m " +
                                    "JOIN FETCH m.player1 " +
                                    "JOIN FETCH m.player2 " +
                                    "LEFT JOIN FETCH m.winner " +
                                    "ORDER BY m.id",
                            Match.class)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .getResultList();
        }
    }
        public  List<Match>  findFinishedByPlayerName(String name, int limit, int offset) {
            try (Session session = sessionFactory.openSession()) {
                return session.createQuery(
                                "FROM Match m " +
                                        "JOIN FETCH m.player1 "
                                        + "JOIN FETCH m.player2 "
                                        + "LEFT JOIN FETCH m.winner " +
                                        "WHERE (m.player1.name = :name OR m.player2.name = :name) " + "ORDER BY m.id", Match.class)
                        .setParameter("name", name)
                        .setFirstResult(offset)
                        .setMaxResults(limit)
                        .getResultList();
            }
    }


}