package se.kth.anderslm.booksdb.model;

import se.kth.anderslm.booksdb.model.exceptions.InsertException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Låtsasdatabas för att testa användargränssnittet.
 */
public class BooksDbMockImpl implements IBooksDb {

    private final List<Book> books = new ArrayList<>();
    private final List<Author> authors = new ArrayList<>();
    private final List<Genre> genres = new ArrayList<>();

    // Skapar testdata
    public BooksDbMockImpl() {

        Author author1 = new Author(1, "Catherine Ricardo", null);
        Author author2 = new Author(2, "J.R.R. Tolkien",
                LocalDate.of(1892, 1, 3));
        Author author3 = new Author(3, "Douglas Adams",
                LocalDate.of(1952, 3, 11));

        authors.add(author1);
        authors.add(author2);
        authors.add(author3);

        Genre genre1 = new Genre(1, "Technology");
        Genre genre2 = new Genre(2, "Education");
        Genre genre3 = new Genre(3, "Fantasy");
        Genre genre4 = new Genre(4, "Science Fiction");
        Genre genre5 = new Genre(5, "Comedy");

        genres.add(genre1);
        genres.add(genre2);
        genres.add(genre3);
        genres.add(genre4);
        genres.add(genre5);

        Book book1 = new Book("9781284231588",
                "Databases Illuminated", 2023, "Studentlitteratur", 4);

        Book book2 = new Book("9780261103252",
                "Lord of The Rings", 1995, "Allen & Unwin", 5);

        Book book3 = new Book("9780330258647",
                "The Hitchhikers Guide to the Galaxy", 1979,
                "Pan Books", 4);

        // Kopplar böcker till författare och genrer
        book1.addAuthor(author1);
        book1.addGenre(genre1);
        book1.addGenre(genre2);

        book2.addAuthor(author2);
        book2.addGenre(genre3);

        book3.addAuthor(author3);
        book3.addGenre(genre4);
        book3.addGenre(genre5);

        books.add(book1);
        books.add(book2);
        books.add(book3);
    }

    // Ingen riktig databasanslutning behövs
    @Override
    public void connect() {
    }

    // Ingen anslutning behöver stängas
    @Override
    public void disconnect() {
    }

    // Söker böcker via titel
    @Override
    public List<Book> findBooksByTitle(String title) {

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getTitle().toLowerCase()
                    .contains(title.toLowerCase())) {
                result.add(book);
            }
        }

        return result;
    }

    // Söker böcker via exakt ISBN
    @Override
    public List<Book> findBooksByIsbn(String isbn) {

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                result.add(book);
            }
        }

        return result;
    }

    // Söker böcker via författarnamn
    @Override
    public List<Book> findBooksByAuthor(String name) {

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            for (Author author : book.getAuthors()) {
                if (author.getName().toLowerCase()
                        .contains(name.toLowerCase())) {

                    result.add(book);

                    // Undviker att samma bok läggs till flera gånger
                    break;
                }
            }
        }

        return result;
    }

    // Söker böcker via betyg
    @Override
    public List<Book> findBooksByRating(int rating) {

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getRating() != null &&
                    book.getRating() == rating) {
                result.add(book);
            }
        }

        return result;
    }

    // Söker böcker via genre
    @Override
    public List<Book> findBooksByGenre(String genre) {

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            for (Genre g : book.getGenres()) {
                if (g.getName().toLowerCase()
                        .contains(genre.toLowerCase())) {

                    result.add(book);
                    break;
                }
            }
        }

        return result;
    }

    // Hämtar alla författare
    @Override
    public List<Author> getAllAuthors() {
        return new ArrayList<>(authors);
    }

    // Hämtar alla genrer
    @Override
    public List<Genre> getAllGenres() {
        return new ArrayList<>(genres);
    }

    // Hämtar författarna till en viss bok
    @Override
    public List<Author> getAuthorsByIsbn(String isbn) {

        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book.getAuthors();
            }
        }

        return new ArrayList<>();
    }

    // Lägger till en bok i listan
    @Override
    public void addBook(Book book) throws InsertException {

        // Kontrollerar att ISBN inte redan finns
        if (!findBooksByIsbn(book.getIsbn()).isEmpty()) {
            throw new InsertException("Boken finns redan.");
        }

        if (book.getAuthors().isEmpty() ||
                book.getGenres().isEmpty()) {
            throw new InsertException(
                    "Boken måste ha författare och genre.");
        }

        if (book.getRating() != null &&
                (book.getRating() < 1 || book.getRating() > 5)) {
            throw new InsertException("Betyget måste vara 1–5.");
        }

        books.add(book);
    }

    // Ändrar betyget på en bok
    @Override
    public void updateRating(String isbn, int rating)
            throws InsertException {

        if (rating < 1 || rating > 5) {
            throw new InsertException("Betyget måste vara 1–5.");
        }

        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                book.setRating(rating);
                return;
            }
        }

        throw new InsertException("Boken hittades inte.");
    }
}