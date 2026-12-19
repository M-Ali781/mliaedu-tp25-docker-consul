package ma.projet.voiture.web;

import lombok.RequiredArgsConstructor;
import ma.projet.voiture.entities.Voiture;
import ma.projet.voiture.repositories.VoitureRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class VoitureController {

    private final VoitureRepository voitureRepository;

    /**
     * Latence artificielle (propriete lab.latency-ms) pour rendre les differences
     * entre clients HTTP mesurables pendant les tests de charge.
     */
    @org.springframework.beans.factory.annotation.Value("${lab.latency-ms:0}")
    private long latencyMs;

    @GetMapping
    public List<Voiture> allCars() throws InterruptedException {
        sleepIfNeeded();
        return voitureRepository.findAll();
    }

    @GetMapping("/byClient/{clientId}")
    public List<Voiture> carsByClient(@PathVariable Long clientId) throws InterruptedException {
        sleepIfNeeded();
        return voitureRepository.findByClientId(clientId);
    }

    @GetMapping("/{id}")
    public Voiture carById(@PathVariable Long id) throws InterruptedException {
        sleepIfNeeded();
        return voitureRepository.findById(id).orElse(null);
    }

    private void sleepIfNeeded() throws InterruptedException {
        if (latencyMs > 0) {
            Thread.sleep(latencyMs);
        }
    }
}
