package com.amigoscode.interview.book;

import com.jayway.jsonpath.JsonPath;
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
class BookIntegrationTest {

    private static final ParameterizedTypeReference<List<String>> STRINGS = new ParameterizedTypeReference<>() {};

    @Autowired
    private WebTestClient client;

    @Test
    void should_return_first_page_sorted_by_id() {
        client.get().uri("/api/books")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(10)
                .jsonPath("$.content[0].title").isEqualTo("1984")
                .jsonPath("$.content[0].author.name").isEqualTo("George Orwell");
    }

    @Test
    void should_honour_page_and_size_params() {
        client.get().uri("/api/books?page=1&size=3")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(3)
                .jsonPath("$.content[0].id").isEqualTo(4);
    }

    @Test
    void should_return_book_with_author_and_reviews() {
        client.get().uri("/api/books/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.title").isEqualTo("1984")
                .jsonPath("$.author.name").isEqualTo("George Orwell")
                .jsonPath("$.reviews.length()").isEqualTo(2);
    }

    @Test
    void should_return_404_when_book_missing() {
        client.get().uri("/api/books/99999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Book with id 99999 not found")
                .jsonPath("$.instance").isEqualTo("/api/books/99999");
    }

    @Test
    void should_create_and_delete_book() {
        var body = client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "title": "Clean Code",
                          "isbn": "9780132350884",
                          "genre": "Software",
                          "price": 39.99,
                          "publishedDate": "2008-08-01"
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class)
                .returnResult().getResponseBody();
        long id = ((Number) JsonPath.read(body, "$.id")).longValue();

        client.get().uri("/api/books/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Clean Code")
                .jsonPath("$.price").isEqualTo(39.99);

        client.delete().uri("/api/books/{id}", id)
                .exchange()
                .expectStatus().isNoContent();

        client.get().uri("/api/books/{id}", id)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void should_return_400_when_book_invalid() {
        client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"title": "", "isbn": "123", "genre": "Software", "price": 0}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.title").exists()
                .jsonPath("$.errors.isbn").exists()
                .jsonPath("$.errors.price").exists()
                .jsonPath("$.errors.publishedDate").exists();
    }

    @Test
    void should_return_409_when_deleting_book_with_reviews() {
        client.delete().uri("/api/books/1")
                .exchange()
                .expectStatus().isEqualTo(409);

        client.get().uri("/api/books/1")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void should_search_by_title_case_insensitively() {
        client.get().uri("/api/books/search?title=DUNE")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[*].title").value(STRINGS, titles -> assertThat(titles).containsExactlyInAnyOrder("Dune", "Dune Messiah"));
    }

    @Test
    void should_search_by_genre_case_insensitively() {
        client.get().uri("/api/books/search?genre=Fantasy")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[*].genre").value(STRINGS, genres -> assertThat(genres).isNotEmpty().containsOnly("Fantasy"))
                .jsonPath("$[*].title").value(STRINGS, titles -> assertThat(titles).contains(
                        "Harry Potter and the Philosophers Stone",
                        "Harry Potter and the Chamber of Secrets"));
    }

    @Test
    void should_search_by_author_name() {
        client.get().uri("/api/books/search?authorName=orwell")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[*].title").value(STRINGS, titles -> assertThat(titles).containsExactlyInAnyOrder("1984", "Animal Farm"));
    }

    @Test
    void should_combine_search_params() {
        client.get().uri("/api/books/search?title=harry&authorName=orwell")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }
}
