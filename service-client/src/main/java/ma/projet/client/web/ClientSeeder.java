package ma.projet.client.web;

import lombok.RequiredArgsConstructor;
import ma.projet.client.entities.Client;
import ma.projet.client.repositories.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!docker")
@RequiredArgsConstructor
public class ClientSeeder implements CommandLineRunner {

    private final ClientRepository clientRepository;

    @Override
    public void run(String... args) {
        if (clientRepository.count() == 0) {
            clientRepository.saveAll(List.of(
                    new Client(null, "Ali", 30),
                    new Client(null, "Kamal", 41),
                    new Client(null, "Amal", 27)
            ));
        }
    }
}
