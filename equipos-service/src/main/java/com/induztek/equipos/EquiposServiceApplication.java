package com.induztek.equipos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class EquiposServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EquiposServiceApplication.class, args);
	}
}