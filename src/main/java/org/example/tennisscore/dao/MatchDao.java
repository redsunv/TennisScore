package org.example.tennisscore.dao;

import org.example.tennisscore.dto.match.MatchResponseDto;
import org.example.tennisscore.entity.Match;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

@Component // Для DAO можно использовать специальную стереотипную аннотацию — @Repository
public class MatchDao {

    // Нет интерфейса для этого класса.
        // Это нарушение Принципа инверсии зависимостей (Dependency Inversion Principle):
        // Принцип гласит, что модули верхних уровней не должны зависеть от модулей нижних уровней,
        // а также они должны зависеть от абстракций. В данном случае вышестоящие модули (сервисы)
        // напрямую зависят от конкретных реализаций репозиториев, что делает систему жёстко связанной.
        // В небольших проектах это не критично, но в крупных — предпочтительно использовать интерфейсы.

    // Лучше вынести тексты HQL запросов в `private static final` константы.
        // Это улучшает читаемость, позволяет переиспользовать запросы и уберегает от опечаток.

    // Для визуального разделения запросов на строки лучше использовать текстовые блоки, а не конкатенацию строк.

    // Название именованного параметра тоже можно вынести в константу с понятным названием.

    // Можно использовать Spring Data JPA (spring-data-jpa).
        // Это позволит значительно сократить код и использовать удобные интерфейсы Page и Pageable.

    // TODO: Класс использует sessionFactory.openSession() для получения сессии.
        // Это ведёт к антипаттерну "Session-per-Operation" ("сессия на операцию")
        // (см. файл "dao.md" в этом же пакете)

    // TODO: Слой DAO не должен управлять транзакциями
        // (см. файл "dao.md" в этом же пакете)

    // TODO: Слой репозиториев должен перехватывать специфичные для технологии исключения
        // и оборачивать их в свои исключения слоя доступа к данным.
        // Это скрывает детали реализации от верхних слоёв и делает их независимыми от деталей реализации репозиториев.
        // Тело каждого метода стоит обернуть в try-catch и отлавливать исключения при работе с БД.
        // Либо добавить механизм автоматической трансляции исключений.
        // Например, это можно сделать создав бин PersistenceExceptionTranslationPostProcessor.
        // Тогда Spring будет сам оборачивать их в исключения из иерархии DataAccessException.

    // В HQL запросах используется ORDER BY без явного указания порядка.
        // По умолчанию это сортировка по возрастанию (ASC).
        // При таком подходе последний сыгранный матч окажется последним в списке и
        // пользователю придётся листать до последней страницы, чтобы найти его в списке завершённых матчей.
        // Лучше использовать сортировку по убыванию и явно указать `ORDER BY m.id DESC`.
        // Это улучшит пользовательский опыт.

    // Таблица хранит только завершённые матчи, поэтому для победителя тоже достаточно JOIN FETCH.

    private final SessionFactory sessionFactory;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора
    public MatchDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // TODO: Репозиторий не должен возвращать DTO.
        // Его задача — работать с JPA Entity.
    public MatchResponseDto save(Match match) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(match);

                // TODO: Слой репозиториев не должен заниматься преобразованием JPA Entity -> DTO.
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



    // Можно countAll
    public long countFinished() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "SELECT COUNT(*) FROM Match ",
                            Long.class)
                    .getSingleResult();
        }
    }

    // Можно countAllByPlayerName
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

    // Можно findAll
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

        // Можно findAllByPlayerName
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