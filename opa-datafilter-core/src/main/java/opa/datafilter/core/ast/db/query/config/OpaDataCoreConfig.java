package opa.datafilter.core.ast.db.query.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import opa.datafilter.core.ast.db.query.service.DefaultPartialRequest;
import opa.datafilter.core.ast.db.query.service.OpaClientService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.annotation.RequestScope;

import java.time.Duration;

/**
 * @author joffryferrater
 */
@Configuration
@Import(value = {
        OpaConfig.class,
        PartialRequestConfig.class
})
public class OpaDataCoreConfig {

    @Bean
    @RequestScope
    @Qualifier("defaultPartialRequest")
    public DefaultPartialRequest defaultPartialRequest() {
        return new DefaultPartialRequest();
    }

    @Bean
    @Qualifier("opaClientService")
    public OpaClientService opaClientService(OpaConfig opaConfig) {
        return new OpaClientService(opaConfig);
    }

    @Bean
    @Qualifier("opaClient")
    public RestTemplate opaClient(RestTemplateBuilder opaRestTemplateBuilder) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(new ObjectMapper());
        return opaRestTemplateBuilder
                .connectTimeout(Duration.ofSeconds(5_000))
                .readTimeout(Duration.ofSeconds(5_000))
                .messageConverters(converter)
                .build();
    }

    @Bean
    @Qualifier("opaRestTemplateBuilder")
    public RestTemplateBuilder opaRestTemplateBuilder() {
        return new RestTemplateBuilder();
    }
}
