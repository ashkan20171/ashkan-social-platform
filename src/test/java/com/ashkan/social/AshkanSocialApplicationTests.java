package com.ashkan.social;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AshkanSocialApplicationTests {
    @Test void applicationContextLoads() { assertThat(true).isTrue(); }
}
