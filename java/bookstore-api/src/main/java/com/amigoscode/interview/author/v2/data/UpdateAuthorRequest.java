package com.amigoscode.interview.author.v2.data;

import com.amigoscode.interview.author.Author;

public record UpdateAuthorRequest(
        String name,
        String bio
) {
    public static Author toAuthor(UpdateAuthorRequest updateAuthorRequest) {
        Author author = new Author();
        author.setName(updateAuthorRequest.name());
        author.setBio(updateAuthorRequest.bio());
        return author;
    }
}
