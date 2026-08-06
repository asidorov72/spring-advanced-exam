package bg.softuni.booknestadvanced.client;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class TransactionFeignConfig {

    private static final String API_KEY_HEADER = "X-API-KEY";

    @Bean
    RequestInterceptor requestInterceptor(
            @Value("${booknest.transactions.api-key}") String apiKey
    ) {
        return requestTemplate ->
                requestTemplate.header(API_KEY_HEADER, apiKey);
    }
}