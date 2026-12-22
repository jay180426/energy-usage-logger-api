package io.github.jay180426.energylogger;

import org.springframework.boot.SpringApplication;

public class TestEnergyUsageLoggerApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(EnergyUsageLoggerApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
