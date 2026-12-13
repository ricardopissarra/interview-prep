package com.amigoscode.interview.author;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class AuthorIntegrationTest {

    @Autowired
    private WebTestClient client;

    @Test
    void should_list_seeded_authors() {
        client.get().uri("/api/authors")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").value(Integer.class, n -> assertThat(n).isGreaterThanOrEqualTo(5))
                .jsonPath("$[0].name").isEqualTo("George Orwell");
    }

    @Test
    void should_return_author_with_books() {
        client.get().uri("/api/authors/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("George Orwell")
                .jsonPath("$.books.length()").isEqualTo(2);
    }

    @Test
    void should_return_404_when_author_missing() {
        client.get().uri("/api/authors/99999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Author not found with id: 99999");
    }

    @Test
    void should_create_update_and_delete_author() {
        long id = createAuthor("Ursula K. Le Guin");

        client.get().uri("/api/authors/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Ursula K. Le Guin")
                .jsonPath("$.createdAt").isNotEmpty();

        client.put().uri("/api/authors/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name": "Ursula Le Guin", "bio": "Updated"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Ursula Le Guin")
                .jsonPath("$.bio").isEqualTo("Updated");

        client.delete().uri("/api/authors/{id}", id)
                .exchange()
                .expectStatus().isNoContent();

        client.get().uri("/api/authors/{id}", id)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void should_return_409_when_deleting_author_with_books() {
        client.delete().uri("/api/authors/1")
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Unable to delete author, because it has books associated");

        client.get().uri("/api/authors/1")
                .exchange()
                .expectStatus().isOk();
    }

    private long createAuthor(String name) {
        var body = client.post().uri("/api/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name": "%s", "bio": "bio"}
                        """.formatted(name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class)
                .returnResult().getResponseBody();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
