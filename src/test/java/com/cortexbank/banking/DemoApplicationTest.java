package com.cortexbank.banking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mockito.MockedStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

class DemoApplicationTest {

    @Test
    void mainDelegatesStartupAndApplicationScansTheBankingBasePackage() {
        String[] args = {"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            DemoApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(DemoApplication.class, args));
        }

        assertThat(DemoApplication.class)
                .hasAnnotation(SpringBootApplication.class);
        assertThat(DemoApplication.class.getPackageName()).isEqualTo("com.cortexbank.banking");
    }
}
