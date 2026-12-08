package se.kth.anderslm.booksdb.model;

import se.kth.anderslm.booksdb.model.exceptions.ConnectionException;
import se.kth.anderslm.booksdb.model.exceptions.SelectException;
import se.kth.anderslm.booksdb.model.exceptions.InsertException;

import java.util.List;

/**
 * This interface declares methods for querying a Books database.
 * Different implementations of this interface handles the connection and
 * queries to a specific DBMS and database, for example a MySQL or a MongoDB
 * database.
 *
 * NB! The methods in the implementation must catch the SQL/MongoDBExceptions thrown
 * by the underlying driver, wrap in a Connection/Insert/SelectException and re-throw the
 * latter exception. This way the interface is the same for both implementations, because the
 * exception type in the method signatures is the same. More info in the mentioned exception classes.
 * 
 * @author anderslm@kth.se
 */
public interface IBooksDb {
    
    /**
     * Connect to the database.
     * @return true on successful connection
     */
    void connect() throws ConnectionException;
    
    void disconnect() throws ConnectionException;

    // Söker böcker via titel
    List<Book> findBooksByTitle(String title) throws SelectException;

    // Söker böcker via ISBN
    List<Book> findBooksByIsbn(String isbn) throws SelectException;

    // Söker böcker via författare
    List<Book> findBooksByAuthor(String name) throws SelectException;

    // Söker böcker via betyg
    List<Book> findBooksByRating(int rating) throws SelectException;

    // Söker böcker via genre
    List<Book> findBooksByGenre(String genre) throws SelectException;

    // Hämtar alla författare
    List<Author> getAllAuthors() throws SelectException;

    // Hämtar alla genrer
    List<Genre> getAllGenres() throws SelectException;

    // Hämtar författarna till en viss bok
    List<Author> getAuthorsByIsbn(String isbn) throws SelectException;

    // Lägger till en bok med författare och genrer
    void addBook(Book book) throws InsertException;

    // Ändrar betyget på en bok
    void updateRating(String isbn, int rating) throws InsertException;
    
    // TODO: Add abstract methods for all inserts, deletes and queries mentioned in the assignment
}
