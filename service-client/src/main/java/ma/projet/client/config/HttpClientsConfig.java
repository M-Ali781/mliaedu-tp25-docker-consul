package ma.projet.client.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class HttpClientsConfig {

    /**
     * Beans non load-balances : utilises quand lab.voiture.base-url pointe une URL fixe
     * (tests, demarrage sans discovery).
     */
    @Bean
    @ConditionalOnProperty(name = "lab.discovery-enabled", havingValue = "false", matchIfMissing = true)
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @ConditionalOnProperty(name = "lab.discovery-enabled", havingValue = "false", matchIfMissing = true)
    public WebClient.Builder directWebClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Beans load-balances : resolution de SERVICE-VOITURE par Eureka/Consul.
     */
    @Bean
    @LoadBalanced
    @ConditionalOnProperty(name = "lab.discovery-enabled", havingValue = "true")
    public RestTemplate loadBalancedRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    @LoadBalanced
    @ConditionalOnProperty(name = "lab.discovery-enabled", havingValue = "true")
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    @ConfigurationProperties(prefix = "lab.voiture")
    public VoitureProperties voitureProperties() {
        return new VoitureProperties();
    }
}
