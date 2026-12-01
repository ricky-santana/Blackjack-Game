package com.blackjack.blackjackgame.shared.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI blackjackOpenApi(){
        return new OpenAPI().info(new Info()
                .title("Blackjack API").version("1.0.0")
                .description("Super efficient Java/Spring blackjack made by Richard :)"));
    }
}
