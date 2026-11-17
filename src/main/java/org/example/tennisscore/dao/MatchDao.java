package org.example.tennisscore.dao;

import org.example.tennisscore.dto.match.CurrentMatchResponseDto;
import org.example.tennisscore.dto.match.MatchResponseDto;
import org.example.tennisscore.entity.Match;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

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
}