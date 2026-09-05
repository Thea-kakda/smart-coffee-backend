package com.smartcoffee.testsupport;

import org.junit.jupiter.api.Tag;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
public abstract class IntegrationTestBase {

    @Container
    protected static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer(
                    DockerImageName.parse(
                            "postgres:17-alpine"));

    @Container
    protected static final RabbitMQContainer RABBIT =
            new RabbitMQContainer(
                    DockerImageName.parse(
                            "rabbitmq:4-management"));

    @Container
    protected static final GenericContainer<?> REDIS =
            new GenericContainer<>(
                    DockerImageName.parse(
                            "redis:7.4-alpine"))
                    .withExposedPorts(6379);

    @Container
    protected static final GenericContainer<?> MINIO =
            new GenericContainer<>(
                    DockerImageName.parse(
                            "minio/minio:latest"))
                    .withCommand("server /data")
                    .withEnv(
                            "MINIO_ROOT_USER",
                            "minioadmin")
                    .withEnv(
                            "MINIO_ROOT_PASSWORD",
                            "minioadmin")
                    .withExposedPorts(9000);

    @DynamicPropertySource
    static void properties(
            DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                POSTGRES::getJdbcUrl);

        registry.add(
                "spring.datasource.username",
                POSTGRES::getUsername);

        registry.add(
                "spring.datasource.password",
                POSTGRES::getPassword);

        registry.add(
                "spring.rabbitmq.host",
                RABBIT::getHost);

        registry.add(
                "spring.rabbitmq.port",
                RABBIT::getAmqpPort);

        registry.add(
                "spring.data.redis.host",
                REDIS::getHost);

        registry.add(
                "spring.data.redis.port",
                () -> REDIS.getMappedPort(6379));

        registry.add(
                "app.minio.endpoint",
                () -> "http://"
                        + MINIO.getHost()
                        + ":"
                        + MINIO.getMappedPort(9000));

        registry.add(
                "app.minio.access-key",
                () -> "minioadmin");

        registry.add(
                "app.minio.secret-key",
                () -> "minioadmin");
    }
}