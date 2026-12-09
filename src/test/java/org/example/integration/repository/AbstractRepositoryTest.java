package org.example.integration.repository;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public abstract class AbstractRepositoryTest {

  @Container
  static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4")
      .withDatabaseName("banking_test")
      .withUsername("test")
      .withPassword("test")
      .withInitScript("schema.sql")
      .withReuse(false);

  static {
    mysql.start();
    System.setProperty("TEST_DB_URL", mysql.getJdbcUrl());
    System.setProperty("TEST_DB_USERNAME", mysql.getUsername());
    System.setProperty("TEST_DB_PASSWORD", mysql.getPassword());
  }
}