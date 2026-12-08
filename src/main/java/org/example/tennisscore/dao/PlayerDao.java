package org.example.tennisscore.dao;


import org.example.tennisscore.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

@Component // Для DAO можно использовать специальную стереотипную аннотацию — @Repository
public class PlayerDao {

    // Нет интерфейса для этого класса.
        // Это нарушение Принципа инверсии зависимостей (Dependency Inversion Principle):
        // Принцип гласит, что модули верхних уровней не должны зависеть от модулей нижних уровней,
        // а также они должны зависеть от абстракций. В данном случае вышестоящие модули (сервисы)
        // напрямую зависят от конкретных реализаций репозиториев, что делает систему жёстко связанной.
        // В небольших проектах это не критично, но в крупных — предпочтительно использовать интерфейсы.

    // Лучше вынести тексты HQL запросов в `private static final` константы.
        // Это улучшает читаемость, позволяет переиспользовать запросы и уберегает от опечаток.

    // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
        // Для визуального разделения запросов на строки лучше использовать текстовые блоки.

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

    // Методы, функционал которых не используется в проекте, не нужны — стоит их удалить.

    private final SessionFactory sessionFactory;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора
    public PlayerDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // Лучше возвращать Optional<Player>, чтобы метод никогда не возвращал null.
    // В БД ID игрока не может быть null, поэтому для аргумента лучше использовать примитив long вместо обёртки
    public Player findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(Player.class, id);

        }
    }

    // Лучше возвращать Optional<Player>, чтобы метод никогда не возвращал null.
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

                // Вызов transaction.rollback() не обёрнут в `try-catch`.
                    // (см. файл "dao.md" в этом же пакете)
                transaction.rollback();
                throw e;
            }

        }

    }

    // TODO: В текущей сигнатуре метод подразумевает возврат абсолютно всех сущностей из таблицы базы данных одним запросом.
        // Это опасный подход с точки зрения производительности и потребления памяти.
        // Если таблица вырастет до значительных размеров (тысячи или миллионы записей), вызов этого метода
        // почти гарантированно приведёт к деградации производительности. Загрузка огромного объёма данных из БД
        // будет чрезвычайно медленной, создавая колоссальную нагрузку и на приложение, и на сервер БД.
        // Что в конечном итоге вызовет OutOfMemoryError — попытка загрузить все записи в память приложения приведёт к переполнению кучи (heap).
        // Метод должен принимать параметры offset (смещение) и limit (количество записей на странице).
    public List<Player> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Player", Player.class).list();
        }

    }

    // В БД ID игрока не может быть null, поэтому для аргумента лучше использовать примитив long вместо обёртки
    public void delete(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                // TODO: Перед удалением сущности не нужно искать её в БД — это лишний запрос.
                    // При реализации ручного метода удаления проще всего написать свой JPQL запрос.
               Player player = session.find(Player.class, id);
                if (player != null) {
                    session.remove(player);
                }
                transaction.commit();
            } catch (Exception e) {

                // Вызов transaction.rollback() не обёрнут в `try-catch`.
                    // (см. файл "dao.md" в этом же пакете)
                transaction.rollback();
                throw e;
            }
    }
}


}






