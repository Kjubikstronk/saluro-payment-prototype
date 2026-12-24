package com.saluro;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Checks that the application starts with all its beans and migrations. */
@SpringBootTest
@ActiveProfiles("test")
class SaluroApplicationTests {

    @Test
    void contextLoads() {
    }
}
