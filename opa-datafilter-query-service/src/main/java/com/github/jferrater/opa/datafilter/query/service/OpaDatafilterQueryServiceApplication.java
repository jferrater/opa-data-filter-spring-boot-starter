package com.github.jferrater.opa.datafilter.query.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;

/**
 * @author joffryferrater
 */
@SpringBootApplication(exclude = {MongoAutoConfiguration.class, DataMongoAutoConfiguration.class})
public class OpaDatafilterQueryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OpaDatafilterQueryServiceApplication.class, args);
	}
}
