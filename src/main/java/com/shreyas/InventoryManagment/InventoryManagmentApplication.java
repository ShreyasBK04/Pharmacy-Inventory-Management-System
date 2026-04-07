package com.shreyas.InventoryManagment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InventoryManagmentApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryManagmentApplication.class, args);
	}

}
