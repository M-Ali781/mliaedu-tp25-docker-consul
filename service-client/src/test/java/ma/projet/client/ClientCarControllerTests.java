package ma.projet.client;

import com.sun.net.httpserver.HttpServer;
import ma.projet.client.web.ClientCarController;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifie que les trois endpoints (rest / feign / webclient) renvoient le meme payload
 * a partir du meme faux service voiture (URL fixe, sans discovery).
 */
@SpringBootTest(properties = {
        "spring.cloud.service-registry.auto-registration.enabled=false",
        "eureka.client.enabled=false",
        "spring.cloud.consul.enabled=false"
})
class ClientCarControllerTests {

    private static final String PAYLOAD =
            "[{\"id\":10,\"marque\":\"Toyota\",\"modele\":\"Yaris\",\"clientId\":1}]";

    private static HttpServer fakeVoiture;

    @Autowired
    private ClientCarController controller;

    @BeforeAll
    static void startFakeVoiture() throws IOException {
        fakeVoiture = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        fakeVoiture.createContext("/api/cars/byClient/1", exchange -> {
            byte[] body = PAYLOAD.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        fakeVoiture.start();
    }

    @AfterAll
    static void stopFakeVoiture() {
        fakeVoiture.stop(0);
    }

    @DynamicPropertySource
    static void voitureUrl(DynamicPropertyRegistry registry) {
        String baseUrl = "http://127.0.0.1:" + fakeVoiture.getAddress().getPort();
        registry.add("lab.voiture.base-url", () -> baseUrl);
        registry.add("lab.feign-url", () -> baseUrl);
    }

    @Test
    void restTemplateReturnsCarOfClient() {
        assertThat(controller.viaRestTemplate(1L)).hasSize(1).first()
                .satisfies(car -> assertThat(car.getMarque()).isEqualTo("Toyota"));
    }

    @Test
    void feignReturnsSamePayload() {
        assertThat(controller.viaFeign(1L)).hasSize(1).first()
                .satisfies(car -> assertThat(car.getModele()).isEqualTo("Yaris"));
    }

    @Test
    void webClientReturnsSamePayload() {
        assertThat(controller.viaWebClient(1L)).hasSize(1).first()
                .satisfies(car -> assertThat(car.getClientId()).isEqualTo(1L));
    }
}
