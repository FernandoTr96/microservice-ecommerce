package com.ecomerce.ms_orders.config.client;

import com.ecomerce.ms_orders.service.client.ProductClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ProductWebClientConfig {

    @Bean
    public ProductClient productClient(WebClient.Builder builder){
        WebClient webClient = builder.clone().baseUrl("http://MS-PRODUCTS").build();
        WebClientAdapter adapter = WebClientAdapter.create(webClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(ProductClient.class);
    }
}
