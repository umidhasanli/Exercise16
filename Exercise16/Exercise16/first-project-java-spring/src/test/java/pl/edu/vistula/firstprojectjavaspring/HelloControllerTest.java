package pl.edu.vistula.firstprojectjavaspring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HelloControllerTest {
    @LocalServerPort
    private int port;

    private RestTestClient client;

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://127.0.0.1:" + port).build();
    }

    @Test
    void rootReturnsPlainText() {
        client.get().uri("/").exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class).isEqualTo("Hello Vistula, in my first Spring controller.");
    }

    @Test
    void greetingDefaultsToWorld() {
        assertThat(greeting("/greeting")).contains("Hello, World!");
    }

    @Test
    void greetingUsesTheNameAndServesTheLogo() {
        assertThat(greeting("/greeting?name=Vistula"))
                .contains("Hello, Vistula!", "src=\"/images/vistula.png\"");

        client.get().uri("/images/vistula.png").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.IMAGE_PNG);
    }

    @Test
    void greetingEscapesHtml() {
        assertThat(greeting("/greeting?name={name}", "Tom & Jerry")).contains("Hello, Tom &amp; Jerry!");
    }

    private String greeting(String path, Object... variables) {
        return client.get().uri(path, variables).exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_HTML)
                .expectBody(String.class).returnResult().getResponseBody();
    }
}
