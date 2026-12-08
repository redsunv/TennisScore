package org.example.tennisscore.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.tennisscore.entity.Match;
import org.example.tennisscore.entity.Player;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import javax.sql.DataSource;

@Configuration
@ComponentScan({
        "org.example.tennisscore.dao",
        "org.example.tennisscore.service",
        "org.example.tennisscore.validator"
})
@PropertySource("classpath:application.properties")
public class DatabaseConfig {

    // TODO: Нарушение Принципа единой ответственности (SRP):
        // Класс отвечает за инфраструктуру базы данных, но при этом сканирует сервисы и валидаторы (service, validator).

    @Value("${db.driver}")
    private String databaseDriver;

    @Value("${db.url}")
    private String databaseUrl;

    @Value("${db.username}")
    private String databaseUserName;

    @Value("${db.password}")
    private String databasePassword;

    @Value("${hibernate.dialect}")
    private String hibernateDialect;

    @Value("${hibernate.show_sql}")
    private String hibernateShowSql;

    @Value("${hibernate.hbm2ddl.auto}")
    private String hibernateHbm2ddlAuto;

    // Этот бин можно не объявлять вручную — Spring регистрирует его автоматически.
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }


    @Bean
    public HikariConfig hikariConfig() {
        HikariConfig hikariConfig = new HikariConfig();

        hikariConfig.setDriverClassName(databaseDriver);
        hikariConfig.setJdbcUrl(databaseUrl);
        hikariConfig.setUsername(databaseUserName);
        hikariConfig.setPassword(databasePassword);

        return hikariConfig;
    }

    @Bean
    public DataSource dataSource(HikariConfig hikariConfig) {
        return new HikariDataSource(hikariConfig);
    }


    // В Spring-проекте лучше не собирать SessionFactory вручную через MetadataSources,
        // а доверить управление фреймворку (в паре с @EnableTransactionManagement):
        // либо через стандартный JPA (LocalContainerEntityManagerFactoryBean + JpaTransactionManager),
        // либо через LocalSessionFactoryBean + HibernateTransactionManager.
    @Bean
    public SessionFactory sessionFactory(DataSource dataSource) {
        StandardServiceRegistry registry =
                new StandardServiceRegistryBuilder()

                        // Можно вынести все строки в константы или использовать готовые из AvailableSettings.
                        .applySetting("hibernate.connection.datasource", dataSource)
                        .applySetting("hibernate.dialect", hibernateDialect)
                        .applySetting("hibernate.show_sql", hibernateShowSql)
                        .applySetting("hibernate.hbm2ddl.auto", hibernateHbm2ddlAuto)
                        .build();

        Metadata metadata =
                new MetadataSources(registry)
                        .addAnnotatedClass(Player.class)
                        .addAnnotatedClass(Match.class)
                        .buildMetadata();

        // Если metadata.buildSessionFactory() выбросит исключение, созданный выше StandardServiceRegistry
            // не будет уничтожен через StandardServiceRegistryBuilder.destroy(registry).
        SessionFactory sessionFactory = metadata.buildSessionFactory();

        // Тело блока if всегда нужно оборачивать в {}
        // Проверка if (sessionFactory == null) избыточна:
            // под капотом metadata.buildSessionFactory() вызывает конструктор new SessionFactoryImpl(),
            // который никогда не возвращает null.
            // И при любой ошибке инициализации Hibernate сам выбросит исключение.
        if (sessionFactory == null) throw new RuntimeException("doesn't create SessionFactory");
        return sessionFactory;
    }

}
