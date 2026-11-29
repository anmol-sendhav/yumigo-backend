package com.yumigo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Needs MySQL and Redis; will be replaced by Testcontainers later")
@SpringBootTest
class YumigoApplicationTests {

    @Test
    void contextLoads() {
    }

}
