package org.example.tennisscore.config;


import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;





import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = DatabaseConfig.class)
class DatabaseConfigTest {

    @Autowired
    private DatabaseConfig databaseConfig;

    @Autowired
    private Environment environment;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private SessionFactory sessionFactory;


    @Test
    void databaseDriver_mustBeReplacedCorrectly() {
        String fieldValue = (String) ReflectionTestUtils
                .getField(databaseConfig, "databaseDriver");
        String envValue = environment.getProperty("db.driver");

        assertThat(fieldValue)
                .as("Поле databaseDriver должно быть заполнено")
                .isEqualTo(envValue);

        assertThat(fieldValue)
                .as("Для PostgreSQL драйвер должен быть org.postgresql.Driver")
                .isEqualTo("org.postgresql.Driver");


    }

    @Test
    void databaseUrl_mustBeReplacedCorrectly() {
        String fieldValue = (String) ReflectionTestUtils
                .getField(databaseConfig, "databaseUrl");
        String envValue = environment.getProperty("db.url");

        assertThat(fieldValue)
                .as("Поле databaseUrl должно быть заполнено")
                .isEqualTo(envValue);

        assertThat(fieldValue)
                .as("Для PostgreSQL url должен быть jdbc:postgresql://localhost:5432/postgres")
                .isEqualTo("jdbc:postgresql://localhost:5432/postgres");


    }

    @Test
    void databaseUserName_mustBeReplacedCorrectly() {
        String fieldValue = (String) ReflectionTestUtils
                .getField(databaseConfig, "databaseUserName");
        String envValue = environment.getProperty("db.username");

        assertThat(fieldValue)
                .as("Поле username должно быть заполнено")
                .isEqualTo(envValue);

        assertThat(fieldValue)
                .as("Для PostgreSQL username должен быть postgres")
                .isEqualTo("postgres");


    }

    @Test
    void databasePassword_mustBeReplacedCorrectly() {
        String fieldValue = (String) ReflectionTestUtils
                .getField(databaseConfig, "databasePassword");
        String envValue = environment.getProperty("db.password");

        assertThat(fieldValue)
                .as("Поле password должно быть заполнено")
                .isEqualTo(envValue);

        assertThat(fieldValue)
                .as("Для PostgreSQL password должен быть 1234")
                .isEqualTo("1234");


    }


    @Test
    void session_shouldOpenAndBeginTransaction() {
        try (Session session = sessionFactory.openSession()) {
            assertThat(session.isOpen())
                    .as("Session должна быть открыта сразу после openSession()")
                    .isTrue();

            Transaction transaction = session.beginTransaction();
            assertThat(transaction)
                    .as("beginTransaction() не должен возвращать null")
                    .isNotNull();
            assertThat(transaction.isActive())
                    .as("Транзакция должна быть активна после beginTransaction()")
                    .isTrue();
            assertThat(transaction.getStatus())
                    .isEqualTo(TransactionStatus.ACTIVE);

        }
    }

    @Test
    void check() {
        System.out.println(applicationContext.getBean(SessionFactory.class));

    }
}




