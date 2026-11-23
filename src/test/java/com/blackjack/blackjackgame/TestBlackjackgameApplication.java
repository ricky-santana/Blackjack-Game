package com.blackjack.blackjackgame;

import org.springframework.boot.SpringApplication;

public class TestBlackjackgameApplication {

	public static void main(String[] args) {
		SpringApplication.from(BlackjackgameApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
