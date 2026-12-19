package ma.projet.voiture.web;

import ma.projet.voiture.entities.Voiture;
import ma.projet.voiture.repositories.VoitureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.cloud.service-registry.auto-registration.enabled=false")
class VoitureApiTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private VoitureRepository voitureRepository;

    @BeforeEach
    void seed() {
        voitureRepository.deleteAll();
        voitureRepository.save(new Voiture(null, "Toyota", "Yaris", 1L));
        voitureRepository.save(new Voiture(null, "Renault", "Clio", 1L));
        voitureRepository.save(new Voiture(null, "Dacia", "Duster", 2L));
    }

    @Test
    void carsByClientFiltersByClientId() {
        Voiture[] cars = restTemplate.getForObject(
                "http://localhost:" + port + "/api/cars/byClient/1", Voiture[].class);
        assertThat(cars).hasSize(2).allMatch(car -> car.getClientId() == 1L);
    }

    @Test
    void allCarsReturnsEveryRow() {
        Voiture[] cars = restTemplate.getForObject("http://localhost:" + port + "/api/cars", Voiture[].class);
        assertThat(cars).hasSize(3);
    }
}
