package com.zeroplate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ZeroplateApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZeroplateApplication.class, args);
	}

}
