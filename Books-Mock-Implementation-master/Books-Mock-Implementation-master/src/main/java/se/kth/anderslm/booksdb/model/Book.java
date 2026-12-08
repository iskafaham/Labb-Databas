package se.kth.anderslm.booksdb.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representerar en bok.
 * Ursprunglig modell av anderslm@kth.se.
 * Anpassad till BooksDB.
 */
public class Book {

    // ISBN är primärnyckeln
    private final String isbn;
    private final String title;
    private final int publicationYear;
    private final String publisher;

    // Integer tillåter null om boken saknar betyg
    private Integer rating;

    // Motsvarar kopplingstabellen T_WrittenBy
    private final List<Author> authors;

    // Motsvarar kopplingstabellen T_BookGenre
    private final List<Genre> genres;

    public Book(String isbn, String title, int publicationYear,
                String publisher, Integer rating) {
        this.isbn = isbn;
        this.title = title;
        this.publicationYear = publicationYear;
        this.publisher = publisher;
        this.rating = rating;

        this.authors = new ArrayList<>();
        this.genres = new ArrayList<>();
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public String getPublisher() {
        return publisher;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    // Returnerar en kopia för att skydda den interna listan
    public List<Author> getAuthors() {
        return new ArrayList<>(authors);
    }

    public List<Genre> getGenres() {
        return new ArrayList<>(genres);
    }

    public void addAuthor(Author author) {
        authors.add(author);
    }

    public void addGenre(Genre genre) {
        genres.add(genre);
    }

    @Override
    public String toString() {
        return title + ", " + isbn + ", " + publicationYear;
    }
}