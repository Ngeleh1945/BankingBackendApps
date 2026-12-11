package org.example.integration.service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Import({ServiceTestcontainersConfiguration.class, ServiceTestPropertiesConfiguration.class})
@Transactional
public abstract class AbstractServiceIntegrationTest {
}