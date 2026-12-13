package com.amigoscode.interview.book;

import com.amigoscode.interview.stats.data.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    /**
     * Eager loading avoids extra queries when you do need the data,
     * but wastes bandwidth, memory, and join cost when you don't, and can create
     * Cartesian products or MultipleBagFetchException errors when multiple collections are joined.
     *
     * Lazy loading keeps initial queries lean and avoids unused data,
     * but can trigger the N+1 query problem in loops and fail with
     * LazyInitializationException if accessed after the persistence
     * context/transaction closes
     * */

    // Fixing the N+1 problem, fetching the authors and reviews in the same query
    @Query("SELECT b from Book b join fetch b.author join fetch b.reviews")
    Page<Book> findAllWithAuthorsAndReviews(Pageable pageable);

    // Another way to fix the N+1 problem is using @EntityGraph, passing the attributes that we fetch
    @Override
    @EntityGraph(
            attributePaths = {
                    "author",
                    "reviews"
            }
    )
    Page<Book> findAll(Pageable pageable);

    @Query("""
            SELECT b from Book b
            LEFT JOIN b.author a
            WHERE (:title is null OR :title = '' OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) 
            AND (:genre is null OR :genre = '' OR LOWER(b.genre) = LOWER(:genre)) 
            AND (:authorName is null OR :authorName = '' OR LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%')))
            """)
    List<Book> searchBooksByParameters(String title, String genre, String authorName);

    @Query("""
        select b.title, AVG(rv.rating) from Book b 
        JOIN b.reviews rv
        GROUP BY b.title
        ORDER BY AVG(rv.rating) desc 
        LIMIT 5
    """)
    List<Rating> getTop5HighestRatedBooks();

    @Query("""
        select b.title, COUNT(rv) from Book b 
        JOIN b.reviews rv
        GROUP BY b.title
        ORDER BY COUNT(rv) desc
        LIMIT 5
    """)
    List<Rating> getMostReviewedBooks();

    @Query("""
        select b.genre, AVG(rv.rating) from Book b 
        JOIN b.reviews rv
        GROUP BY b.genre
        ORDER BY AVG(rv.rating) desc
    """)
    List<Rating> averageRatingByGenre();


    @Query("""
        select 
             CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        from Book b
        join b.categories c
        where c.id = :id
    """)
    boolean existsWithCategoryId(Long id);
}
