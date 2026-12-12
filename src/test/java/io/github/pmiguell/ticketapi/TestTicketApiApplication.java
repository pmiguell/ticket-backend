package io.github.pmiguell.ticketapi;

import org.springframework.boot.SpringApplication;

public class TestTicketApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(TicketApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
