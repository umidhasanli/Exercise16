package pl.edu.vistula.firstrestapispring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductControllerTest {
    private static final String PRODUCTS = "/api/v1/products";

    @Autowired
    private JdbcTemplate database;

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://127.0.0.1:" + port).build();
    }

    @Test
    void productsCanBeCreatedReadUpdatedAndDeleted() {
        client.get().uri(PRODUCTS).exchange()
                .expectStatus().isOk().expectBody().json("[]");

        client.post().uri(PRODUCTS).contentType(APPLICATION_JSON)
                .body(Map.of("name", "First product")).exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isNumber()
                .jsonPath("$.name").isEqualTo("First product");

        Long id = database.queryForObject("SELECT id FROM products WHERE name = ?", Long.class, "First product");
        String url = PRODUCTS + "/" + id;
        String original = "{\"id\":%d,\"name\":\"First product\"}".formatted(id);

        client.get().uri(url).exchange()
                .expectStatus().isOk().expectBody().json(original);

        client.put().uri(url).contentType(APPLICATION_JSON)
                .body(Map.of("name", "Updated product")).exchange()
                .expectStatus().isOk().expectBody().json(original);

        assertThat(database.queryForObject("SELECT name FROM products WHERE id = ?", String.class, id))
                .isEqualTo("Updated product");

        String updated = "{\"id\":%d,\"name\":\"Updated product\"}".formatted(id);
        client.get().uri(url).exchange()
                .expectStatus().isOk().expectBody().json(updated);
        client.get().uri(PRODUCTS).exchange()
                .expectStatus().isOk().expectBody().json("[" + updated + "]");

        client.delete().uri(url).exchange()
                .expectStatus().isNoContent().expectBody().isEmpty();
        assertThat(database.queryForObject("SELECT COUNT(*) FROM products", Long.class)).isZero();
        client.get().uri(url).exchange().expectStatus().isNotFound();
    }

    @Test
    void missingProductsReturnTheSameErrorForReadUpdateAndDelete() {
        String url = PRODUCTS + "/999";
        String error = "{\"message\":\"Product with 999 not found\"}";

        client.get().uri(url).exchange()
                .expectStatus().isNotFound().expectBody().json(error);
        client.put().uri(url).contentType(APPLICATION_JSON)
                .body(Map.of("name", "Missing")).exchange()
                .expectStatus().isNotFound().expectBody().json(error);
        client.delete().uri(url).exchange()
                .expectStatus().isNotFound().expectBody().json(error);
    }

    @Test
    void swaggerDocumentsAllFiveOperations() {
        client.get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk();
        client.get().uri("/v3/api-docs").exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/api/v1/products'].get").exists()
                .jsonPath("$.paths['/api/v1/products'].post").exists()
                .jsonPath("$.paths['/api/v1/products/{id}'].get").exists()
                .jsonPath("$.paths['/api/v1/products/{id}'].put").exists()
                .jsonPath("$.paths['/api/v1/products/{id}'].delete").exists();
    }
}
