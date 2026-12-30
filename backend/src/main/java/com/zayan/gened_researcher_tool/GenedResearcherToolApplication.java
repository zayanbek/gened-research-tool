package com.zayan.gened_researcher_tool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class GenedResearcherToolApplication {

	public static void main(String[] args) {
		SpringApplication.run(GenedResearcherToolApplication.class, args);
	}

}
