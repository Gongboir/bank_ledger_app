package com.Bruis3r.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * main config for the node audit service
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate RestTemplate() {
        return new RestTemplate();
    }

}
