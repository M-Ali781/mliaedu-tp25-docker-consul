package ma.projet.client.web;

import lombok.RequiredArgsConstructor;
import ma.projet.client.config.VoitureProperties;
import ma.projet.client.entities.Voiture;
import ma.projet.client.ws.VoitureFeignClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Trois endpoints identiques (meme service cible, meme payload) pour comparer
 * RestTemplate, Feign et WebClient (mode bloquant via block()).
 */
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientCarController {

    private final RestTemplate restTemplate;
    private final WebClient.Builder webClientBuilder;
    private final VoitureFeignClient feignClient;
    private final VoitureProperties properties;

    @GetMapping("/{id}/car/rest")
    public List<Voiture> viaRestTemplate(@PathVariable Long id) {
        String url = properties.getBaseUrl() + "/api/cars/byClient/" + id;
        return restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Voiture>>() {
        }).getBody();
    }

    @GetMapping("/{id}/car/feign")
    public List<Voiture> viaFeign(@PathVariable Long id) {
        return feignClient.carsByClient(id);
    }

    @GetMapping("/{id}/car/webclient")
    public List<Voiture> viaWebClient(@PathVariable Long id) {
        return webClientBuilder.baseUrl(properties.getBaseUrl()).build()
                .get()
                .uri("/api/cars/byClient/{clientId}", id)
                .retrieve()
                .bodyToFlux(Voiture.class)
                .collectList()
                .block();
    }
}
