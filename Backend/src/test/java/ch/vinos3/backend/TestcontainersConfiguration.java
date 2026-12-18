package ch.vinos3.backend;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.mysql.MySQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    MySQLContainer mysqlContainer() {
        return new MySQLContainer("mysql:8.4");
    }

    @Bean
    GenericContainer<?> redisContainer() {
        return new GenericContainer<>("redis:7").withExposedPorts(6379);
    }

    @Bean
    DynamicPropertyRegistrar containerProperties(
            MySQLContainer mysqlContainer, GenericContainer<?> redisContainer) {

        return registry -> {
            registry.add("spring.datasource.url", mysqlContainer::getJdbcUrl);

            registry.add("spring.datasource.username", mysqlContainer::getUsername);

            registry.add("spring.datasource.password", mysqlContainer::getPassword);

            registry.add("spring.data.redis.host", redisContainer::getHost);

            registry.add("spring.data.redis.port", redisContainer::getFirstMappedPort);
        };
    }
}