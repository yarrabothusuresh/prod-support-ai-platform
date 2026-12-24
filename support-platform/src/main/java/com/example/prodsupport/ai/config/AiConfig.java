package com.example.prodsupport.ai.config;

import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfig {

    @Bean
    @ConditionalOnMissingBean
    public OllamaApi ollamaApi(AiProperties properties,
                               JsonMapper jsonMapper,
                               ObjectProvider<WebClient.Builder> webClientBuilderProvider) {
        JacksonJsonHttpMessageConverter jacksonConverter = new JacksonJsonHttpMessageConverter(jsonMapper);
        jacksonConverter.setSupportedMediaTypes(List.of(
                MediaType.APPLICATION_JSON,
                MediaType.APPLICATION_OCTET_STREAM,
                new MediaType("application", "*+json")
        ));

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        int timeoutSec = properties.getTimeoutSeconds() > 0 ? properties.getTimeoutSeconds() : 60;
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSec));

        RestClient.Builder restClientBuilder = RestClient.builder()
                .requestFactory(requestFactory)
                .configureMessageConverters(converters -> converters.withJsonConverter(jacksonConverter));

        WebClient.Builder webClientBuilder = webClientBuilderProvider.getIfAvailable(WebClient::builder);

        return OllamaApi.builder()
                .baseUrl(properties.getBaseUrl())
                .restClientBuilder(restClientBuilder)
                .webClientBuilder(webClientBuilder)
                .build();
    }

    @Bean
    public RestClientCustomizer restClientCustomizer(JsonMapper jsonMapper) {
        return restClientBuilder -> {
            JacksonJsonHttpMessageConverter converter = new JacksonJsonHttpMessageConverter(jsonMapper);
            converter.setSupportedMediaTypes(List.of(
                    MediaType.APPLICATION_JSON,
                    MediaType.APPLICATION_OCTET_STREAM,
                    new MediaType("application", "*+json")
            ));
            restClientBuilder.configureMessageConverters(converters -> converters.withJsonConverter(converter));
        };
    }
}
