package com.joelsongho.portfolio_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "app.seed.enabled=false")
class PortfolioApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
