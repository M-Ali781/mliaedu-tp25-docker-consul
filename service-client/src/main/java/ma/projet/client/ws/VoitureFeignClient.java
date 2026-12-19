package ma.projet.client.ws;

import ma.projet.client.entities.Voiture;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "SERVICE-VOITURE", url = "${lab.feign-url:}")
public interface VoitureFeignClient {

    @GetMapping("/api/cars/byClient/{clientId}")
    List<Voiture> carsByClient(@PathVariable("clientId") Long clientId);
}
