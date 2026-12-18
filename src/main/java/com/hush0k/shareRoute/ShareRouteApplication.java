package com.hush0k.shareRoute;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShareRouteApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShareRouteApplication.class, args);
	}

}
