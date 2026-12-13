package com.amigoscode.interview.author.v2.data;

import com.amigoscode.interview.author.Author;

public record NewAuthorRequest(
        String name,
        String bio
) {
    public static Author toAuthor(NewAuthorRequest newAuthorRequest) {
        Author author = new Author();
        author.setName(newAuthorRequest.name);
        author.setBio(newAuthorRequest.bio);
        return author;
    }
}
