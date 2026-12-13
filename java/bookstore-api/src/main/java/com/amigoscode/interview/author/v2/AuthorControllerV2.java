package com.amigoscode.interview.author.v2;

import com.amigoscode.interview.author.Author;
import com.amigoscode.interview.author.AuthorService;
import com.amigoscode.interview.author.v2.data.AuthorResponse;
import com.amigoscode.interview.author.v2.data.NewAuthorRequest;
import com.amigoscode.interview.author.v2.data.UpdateAuthorRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v2/authors")
public class AuthorControllerV2 {
    private final AuthorService authorService;

    public AuthorControllerV2(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping
    public ResponseEntity<List<AuthorResponse>> getAllAuthors() {
        return ResponseEntity.ok(
                authorService.getAllAuthors().stream()
                        .map(AuthorResponse::from)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthorById(@PathVariable Long id) {
        return ResponseEntity.ok(
                AuthorResponse.from(authorService.getAuthorById(id))
        );
    }

    @PostMapping
    public ResponseEntity<AuthorResponse> createAuthor(@RequestBody NewAuthorRequest author) {
        Author created = authorService.createAuthor(NewAuthorRequest.toAuthor(author));
        return new ResponseEntity<>(AuthorResponse.from(created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuthorResponse> updateAuthor(
            @PathVariable Long id,
            @RequestBody UpdateAuthorRequest author) {

        var updateAuthor = authorService.updateAuthor(
                id,
                UpdateAuthorRequest.toAuthor(author)
        );
        return ResponseEntity.ok(
                AuthorResponse.from(updateAuthor)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }
}
