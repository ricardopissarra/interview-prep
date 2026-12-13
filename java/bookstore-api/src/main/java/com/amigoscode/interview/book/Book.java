package com.amigoscode.interview.book;

import com.amigoscode.interview.author.Author;
import com.amigoscode.interview.category.Category;
import com.amigoscode.interview.review.Review;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String isbn;

    private String genre;

    private BigDecimal price;

    private LocalDate publishedDate;

    @ManyToOne
    @JoinColumn(name = "author_id")
    @JsonIgnoreProperties({"books"})
    private Author author;

    @OneToMany(mappedBy = "book")
    @JsonIgnoreProperties({"book"})
    private List<Review> reviews = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "book_category",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"),
            foreignKey = @ForeignKey(name = "fk_book_category_category",
            foreignKeyDefinition =
                    "FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE CASCADE"))
    @JsonIgnoreProperties({"books"})
    private Set<Category> categories = new HashSet<>();

    public void addCategory(Category c) {
        categories.add(c);
        c.getBooks().add(this);
    }

    public void removeCategory(Category c) {
        if (categories.contains(c)) {
            c.getBooks().remove(this);
        }
    }
}
