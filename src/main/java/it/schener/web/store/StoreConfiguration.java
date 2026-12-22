package it.schener.web.store;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Chooses the store: Upstash if its address and password are configured, otherwise only the memory. */
@Configuration
class StoreConfiguration {

    @Bean
    MatchStore matchStore(@Value("${schener.store.url}") String url, @Value("${schener.store.token}") String token) {
        boolean configured = !url.isBlank() && !token.isBlank();
        LoggerFactory.getLogger(MatchStore.class).info(configured
                ? "Matches are saved in Upstash" : "Matches are only in memory: they are lost when the application stops");
        return configured ? new UpstashStore(url.strip(), token.strip()) : new NoStore();
    }
}
