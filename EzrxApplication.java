package com.example.ezrx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EzrxApplication {

	public static void main(String[] args) {
		SpringApplication.run(EzrxApplication.class, args);
	}

}
