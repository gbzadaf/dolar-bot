package com.gabrielf.dolar_bot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"telegram.token=teste", "telegram.chat-id=1"})
class DolarBotApplicationTests {

	@Test
	void contextLoads() {
	}

}
