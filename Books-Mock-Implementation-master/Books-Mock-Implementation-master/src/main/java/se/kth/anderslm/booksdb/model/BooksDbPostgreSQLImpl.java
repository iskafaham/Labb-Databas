package se.kth.anderslm.booksdb.model;

import se.kth.anderslm.booksdb.model.exceptions.ConnectionException;
import se.kth.anderslm.booksdb.model.exceptions.SelectException;
import se.kth.anderslm.booksdb.model.exceptions.InsertException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 * Implementerar IBooksDb och kommunicerar med
 * PostgreSQL genom JDBC.
 */
public class BooksDbPostgreSQLImpl implements IBooksDb {

    // En gemensam anslutning under applikationens livstid
    private Connection connection;

    // Adress, port och databasnamn
    private final String url =
            "jdbc:postgresql://localhost:5432/booksdb";

    private final String user;
    private final String password;

    // Tar emot användaruppgifter för databasanslutningen
    public BooksDbPostgreSQLImpl(String user, String password) {
        this.user = user;
        this.password = password;
    }

    // Skapar en anslutning till databasen
    @Override
    public void connect() throws ConnectionException {
        try {
            // Undviker att skapa flera anslutningar
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        url, user, password);
            }
        } catch (SQLException e) {
            // Skickar felet vidare till anropande metod
            throw new ConnectionException(e.getMessage(), e);
        }
    }

    // Stänger anslutningen när den inte längre behövs
    @Override
    public void disconnect() throws ConnectionException {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new ConnectionException(e.getMessage(), e);
        }
    }

    // A
    // Söker efter böcker via hela eller delar av titeln
    @Override
    public List<Book> findBooksByTitle(String title)
            throws SelectException {

        // ILIKE söker oberoende av stora och små bokstäver
        String sql = "SELECT * FROM T_Book WHERE title ILIKE ?";

        // % tillåter sökning på delar av titeln
        return searchBooks(sql, "%" + title + "%");
    }

    // A
    // Söker efter en bok med ett exakt ISBN
    @Override
    public List<Book> findBooksByIsbn(String isbn)
            throws SelectException {

        String sql = "SELECT * FROM T_Book WHERE ISBN = ?";

        return searchBooks(sql, isbn);
    }

    // A
    // Söker efter böcker via författarens namn
    @Override
    public List<Book> findBooksByAuthor(String name)
            throws SelectException {

        // JOIN kopplar böcker och författare via T_WrittenBy
        // DISTINCT förhindrar duplicerade böcker
        String sql = """
                SELECT DISTINCT b.*
                FROM T_Book b
                JOIN T_WrittenBy w ON b.ISBN = w.ISBN
                JOIN T_Author a ON w.authorID = a.authorID
                WHERE a.name ILIKE ?
                """;

        return searchBooks(sql, "%" + name + "%");
    }

    // A
    // Söker efter böcker med ett specifikt betyg
    @Override
    public List<Book> findBooksByRating(int rating)
            throws SelectException {

        String sql = "SELECT * FROM T_Book WHERE rating = ?";

        return searchBooks(sql, rating);
    }

    // A
    // Söker efter böcker via genrens namn
    @Override
    public List<Book> findBooksByGenre(String genre)
            throws SelectException {

        // JOIN kopplar böcker och genrer via T_BookGenre
        String sql = """
                SELECT DISTINCT b.*
                FROM T_Book b
                JOIN T_BookGenre bg ON b.ISBN = bg.ISBN
                JOIN T_Genre g ON bg.genreID = g.genreID
                WHERE g.name ILIKE ?
                """;

        return searchBooks(sql, "%" + genre + "%");
    }

    // A
    // Gemensam hjälpmetod för alla boksökningar
    private List<Book> searchBooks(String sql, Object parameter)
            throws SelectException {

        List<Book> books = new ArrayList<>();

        // Förbereder SQL-frågan
        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            // Sätter värdet för frågetecknet (?)
            stmt.setObject(1, parameter);

            // Kör SQL-frågan och hämtar resultatet
            try (ResultSet rs = stmt.executeQuery()) {

                // Läser en rad i taget
                while (rs.next()) {

                    // Skapar en bok från databasens information
                    Book book = new Book(
                            rs.getString("ISBN"),
                            rs.getString("title"),
                            rs.getInt("publicationYear"),
                            rs.getString("publisher"),
                            rs.getObject("rating", Integer.class)
                    );

                    // Lägger till boken i listan
                    books.add(book);
                }
            }

        } catch (SQLException e) {
            throw new SelectException(e.getMessage(), e);
        }

        // Fyller varje bokobjekt med dess författare och genrer
        for (Book book : books) {

            for (Author author : getAuthorsByIsbn(book.getIsbn())) {
                book.addAuthor(author);
            }

            for (Genre genre : getGenresByIsbn(book.getIsbn())) {
                book.addGenre(genre);
            }
        }

        return books;
    }

    // B
    // Hämtar befintliga författare från databasen
    @Override
    public List<Author> getAllAuthors() throws SelectException {

        String sql = "SELECT * FROM T_Author";
        List<Author> authors = new ArrayList<>();

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Mappar varje rad till ett Author-objekt
            while (rs.next()) {
                authors.add(new Author(
                        rs.getInt("authorID"),
                        rs.getString("name"),
                        rs.getObject("birthDate", LocalDate.class)
                ));
            }

            return authors;

        } catch (SQLException e) {
            throw new SelectException(e.getMessage(), e);
        }
    }

    // B
    // Hämtar befintliga genrer från databasen
    @Override
    public List<Genre> getAllGenres() throws SelectException {

        String sql = "SELECT * FROM T_Genre";
        List<Genre> genres = new ArrayList<>();

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Mappar varje rad till ett Genre-objekt
            while (rs.next()) {
                genres.add(new Genre(
                        rs.getInt("genreID"),
                        rs.getString("name")
                ));
            }

            return genres;

        } catch (SQLException e) {
            throw new SelectException(e.getMessage(), e);
        }
    }

    // A, D
    // Hämtar alla författare som tillhör en specifik bok
    @Override
    public List<Author> getAuthorsByIsbn(String isbn)
            throws SelectException {

        // Hämtar endast författare kopplade till angivet ISBN
        String sql = """
                SELECT a.*
                FROM T_Author a
                JOIN T_WrittenBy w ON a.authorID = w.authorID
                WHERE w.ISBN = ?
                """;

        List<Author> authors = new ArrayList<>();

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            // Ersätter frågans första parameter
            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    authors.add(new Author(
                            rs.getInt("authorID"),
                            rs.getString("name"),
                            rs.getObject("birthDate", LocalDate.class)
                    ));
                }
            }

            return authors;

        } catch (SQLException e) {
            throw new SelectException(e.getMessage(), e);
        }
    }

    // A
    // Hämtar alla genrer som tillhör en specifik bok
    private List<Genre> getGenresByIsbn(String isbn)
            throws SelectException {

        // Använder kopplingstabellen T_BookGenre
        String sql = """
                SELECT g.*
                FROM T_Genre g
                JOIN T_BookGenre bg ON g.genreID = bg.genreID
                WHERE bg.ISBN = ?
                """;

        List<Genre> genres = new ArrayList<>();

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    genres.add(new Genre(
                            rs.getInt("genreID"),
                            rs.getString("name")
                    ));
                }
            }

            return genres;

        } catch (SQLException e) {
            throw new SelectException(e.getMessage(), e);
        }
    }

    // C
    // Uppdaterar betyget för en specifik bok
    @Override
    public void updateRating(String isbn, int rating)
            throws InsertException {

        // Kontrollerar att betyget är giltigt
        if (rating < 1 || rating > 5) {
            throw new InsertException("Betyget måste vara 1–5.");
        }

        String sql = "UPDATE T_Book SET rating = ? WHERE ISBN = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            // Parametrarna anges i samma ordning som frågetecknen
            stmt.setInt(1, rating);
            stmt.setString(2, isbn);

            // executeUpdate returnerar antal påverkade rader
            if (stmt.executeUpdate() != 1) {
                throw new InsertException("Boken hittades inte.");
            }

        } catch (SQLException e) {
            throw new InsertException(e.getMessage(), e);
        }
    }

    // B
    // Lägger till en bok och dess relationer i en transaktion
    @Override
    public void addBook(Book book) throws InsertException {

        // En ny bok måste ha minst en författare och genre
        if (book.getAuthors().isEmpty() ||
                book.getGenres().isEmpty()) {
            throw new InsertException(
                    "Boken måste ha författare och genre.");
        }

        // Lägger till själva boken
        String bookSql = """
                INSERT INTO T_Book
                (ISBN, title, publicationYear, publisher, rating)
                VALUES (?, ?, ?, ?, ?)
                """;

        // Skapar relationen mellan bok och författare
        String authorSql = """
                INSERT INTO T_WrittenBy (ISBN, authorID)
                VALUES (?, ?)
                """;

        // Skapar relationen mellan bok och genre
        String genreSql = """
                INSERT INTO T_BookGenre (ISBN, genreID)
                VALUES (?, ?)
                """;

        try {
            // Stänger av auto-commit för att starta en transaktion
            connection.setAutoCommit(false);

            // Alla statements stängs automatiskt
            try (PreparedStatement bookStmt =
                         connection.prepareStatement(bookSql);
                 PreparedStatement authorStmt =
                         connection.prepareStatement(authorSql);
                 PreparedStatement genreStmt =
                         connection.prepareStatement(genreSql)) {

                // Hämtar värden från Book-objektet
                bookStmt.setString(1, book.getIsbn());
                bookStmt.setString(2, book.getTitle());
                bookStmt.setInt(3, book.getPublicationYear());
                bookStmt.setString(4, book.getPublisher());

                // Tillåter null om boken ännu inte har ett betyg
                bookStmt.setObject(5, book.getRating(), Types.INTEGER);

                bookStmt.executeUpdate();

                // Lägger till en koppling för varje författare
                for (Author author : book.getAuthors()) {
                    authorStmt.setString(1, book.getIsbn());
                    authorStmt.setInt(2, author.getAuthorID());
                    authorStmt.executeUpdate();
                }

                // Lägger till en koppling för varje genre
                for (Genre genre : book.getGenres()) {
                    genreStmt.setString(1, book.getIsbn());
                    genreStmt.setInt(2, genre.getGenreID());
                    genreStmt.executeUpdate();
                }

                // Bekräftar alla ändringar när allt har lyckats
                connection.commit();

            } catch (SQLException | RuntimeException e) {

                // Ångrar transaktionens ändringar vid fel
                connection.rollback();

                // Skickar felet vidare
                throw e;

            } finally {

                // Återställer automatisk commit
                connection.setAutoCommit(true);
            }

        } catch (SQLException | RuntimeException e) {
            throw new InsertException(e.getMessage(), e);
        }
    }
}