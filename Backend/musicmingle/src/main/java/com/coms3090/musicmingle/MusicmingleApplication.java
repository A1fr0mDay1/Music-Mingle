package com.coms3090.musicmingle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@SpringBootApplication
@EnableJpaRepositories
public class MusicmingleApplication {

	public static void main(String[] args) {
		SpringApplication.run(MusicmingleApplication.class, args);
	}

}
