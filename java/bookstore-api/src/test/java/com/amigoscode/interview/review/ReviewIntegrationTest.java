package com.amigoscode.interview.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ReviewIntegrationTest {

    private static final ParameterizedTypeReference<List<String>> STRINGS = new ParameterizedTypeReference<>() {};

    @Autowired
    private WebTestClient client;

    @Test
    void should_return_reviews_of_book() {
        client.get().uri("/api/reviews/book/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[*].reviewerName").value(STRINGS, names -> assertThat(names).containsExactlyInAnyOrder("Alice Johnson", "Bob Smith"));
    }

    @Test
    void should_return_empty_page_for_book_without_reviews() {
        client.get().uri("/api/reviews/book/99999")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(0);
    }

    @Test
    void should_create_review_for_book() {
        client.post().uri("/api/reviews/book/10")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"reviewerName": "Paul Young", "content": "Lovely.", "rating": 4}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNumber()
                .jsonPath("$.reviewerName").isEqualTo("Paul Young");

        client.get().uri("/api/reviews/book/10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[*].reviewerName").value(STRINGS, names -> assertThat(names).contains("Paul Young"));
    }

    @Test
    void should_return_404_when_reviewing_missing_book() {
        client.post().uri("/api/reviews/book/99999")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"reviewerName": "Paul Young", "content": "Lovely.", "rating": 4}
                        """)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Book not found with id: 99999");
    }

    @Test
    void should_return_400_when_review_invalid() {
        client.post().uri("/api/reviews/book/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"reviewerName": "Paul", "content": "", "rating": -1}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.content").exists()
                .jsonPath("$.errors.rating").exists();
    }
}
