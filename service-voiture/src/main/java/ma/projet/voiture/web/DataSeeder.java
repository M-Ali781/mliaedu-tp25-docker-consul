package ma.projet.voiture.web;

import lombok.RequiredArgsConstructor;
import ma.projet.voiture.entities.Voiture;
import ma.projet.voiture.repositories.VoitureRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!docker")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final VoitureRepository voitureRepository;

    @Override
    public void run(String... args) {
        if (voitureRepository.count() > 0) {
            return;
        }
        voitureRepository.saveAll(List.of(
                new Voiture(null, "Toyota", "Yaris", 1L),
                new Voiture(null, "Renault", "Clio", 1L),
                new Voiture(null, "Dacia", "Duster", 2L),
                new Voiture(null, "Peugeot", "208", 3L)
        ));
    }
}
