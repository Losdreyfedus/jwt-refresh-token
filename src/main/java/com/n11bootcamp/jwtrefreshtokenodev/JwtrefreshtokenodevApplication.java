package com.n11bootcamp.jwtrefreshtokenodev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

@SpringBootApplication
@EnableRedisRepositories
public class JwtrefreshtokenodevApplication {

	public static void main(String[] args) {
		SpringApplication.run(JwtrefreshtokenodevApplication.class, args);
	}

}
