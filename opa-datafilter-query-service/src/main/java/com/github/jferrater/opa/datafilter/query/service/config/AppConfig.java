package com.github.jferrater.opa.datafilter.query.service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application configuration for OPA Query Service.
 *
 * @author joffryferrater
 */
@Configuration
public class AppConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OPA Data Filter Query Service API")
                        .version("0.2.0")
                        .description("Microservice for previewing and verifying OPA partial request translations into SQL and MongoDB queries.")
                        .contact(new Contact().name("Joffry Ferrater").url("https://github.com/jferrater"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
