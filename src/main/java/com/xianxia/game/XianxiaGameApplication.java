package com.xianxia.game;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = "com.xianxia.game")
@EntityScan("com.xianxia.game.entity")
public class XianxiaGameApplication {

	public static void main(String[] args) {
		SpringApplication.run(XianxiaGameApplication.class, args);
	}

}
