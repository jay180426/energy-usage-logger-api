package io.github.jay180426.energylogger;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class EnergyUsageLoggerApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
