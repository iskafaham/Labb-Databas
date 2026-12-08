package se.kth.anderslm.booksdb.view;

import javafx.application.Platform;
import se.kth.anderslm.booksdb.model.Book;
import se.kth.anderslm.booksdb.model.Author;
import se.kth.anderslm.booksdb.model.Genre;
import se.kth.anderslm.booksdb.model.IBooksDb;
import se.kth.anderslm.booksdb.model.SearchMode;
import se.kth.anderslm.booksdb.model.exceptions.ConnectionException;
import se.kth.anderslm.booksdb.model.exceptions.SelectException;
import se.kth.anderslm.booksdb.model.exceptions.InsertException;

import java.util.List;

import static javafx.scene.control.Alert.AlertType.*;

/**
 * Hanterar användarens handlingar och uppdaterar vyn.
 * Ursprunglig implementation av anderslm@kth.se.
 */
public class Controller {

    private final BooksView booksView; // View
    private final IBooksDb booksDb;    // Model

    // Kopplar samman modellen och vyn
    public Controller(IBooksDb booksDb, BooksView booksView) {
        this.booksDb = booksDb;
        this.booksView = booksView;
    }

    // Ansluter till databasen
    protected void onConnectSelected() {
        try {
            booksDb.connect();

            booksView.showAlertAndWait(
                    "Connected to database.", CONFIRMATION);

        } catch (ConnectionException e) {
            booksView.showAlertAndWait(
                    e.getMessage(), ERROR);
        }
    }

    // Stänger databasanslutningen
    protected void onDisconnectSelected() {
        try {
            booksDb.disconnect();

            booksView.displayBooks(List.of());

            booksView.showAlertAndWait(
                    "Connection closed.", CONFIRMATION);

        } catch (ConnectionException e) {
            booksView.showAlertAndWait(
                    e.getMessage(), ERROR);
        }
    }

    // Stänger anslutningen och avslutar programmet
    protected void onExitSelected() {
        try {
            booksDb.disconnect();

        } catch (ConnectionException e) {
            booksView.showAlertAndWait(
                    e.getMessage(), ERROR);
        } finally {
            Platform.exit();
        }
    }

    // A
    // Hanterar användarens sökning
    protected void onSearchSelected(String searchFor, SearchMode mode) {

        // Kontrollerar att användaren har skrivit något
        if (searchFor == null || searchFor.isBlank()) {
            booksView.showAlertAndWait(
                    "Enter a search string!", WARNING);
            return;
        }

        searchFor = searchFor.trim();

        try {
            List<Book> result;

            // Anropar rätt metod beroende på sökalternativ
            switch (mode) {
                case Title:
                    result = booksDb.findBooksByTitle(searchFor);
                    break;

                case ISBN:
                    result = booksDb.findBooksByIsbn(searchFor);
                    break;

                case Author:
                    result = booksDb.findBooksByAuthor(searchFor);
                    break;

                case Rating:
                    // Omvandlar texten till ett heltal
                    int rating = Integer.parseInt(searchFor);

                    if (rating < 1 || rating > 5) {
                        booksView.showAlertAndWait(
                                "Rating must be between 1 and 5.",
                                WARNING);
                        return;
                    }

                    result = booksDb.findBooksByRating(rating);
                    break;

                case Genre:
                    result = booksDb.findBooksByGenre(searchFor);
                    break;

                default:
                    result = List.of();
            }

            // Visar sökresultatet i tabellen
            booksView.displayBooks(result);

            if (result.isEmpty()) {
                booksView.showAlertAndWait(
                        "No results found.", INFORMATION);
            }

        } catch (NumberFormatException e) {
            booksView.showAlertAndWait(
                    "Enter a valid rating.", WARNING);

        } catch (Exception e) {
            booksView.showAlertAndWait(
                    "Database error: " + e.getMessage(), ERROR);
        }
    }

    // B
    // Hämtar författare till formuläret
    protected List<Author> getAllAuthors() throws SelectException {
        return booksDb.getAllAuthors();
    }

    // B
    // Hämtar genrer till formuläret
    protected List<Genre> getAllGenres() throws SelectException {
        return booksDb.getAllGenres();
    }

    // B
    // Lägger till en ny bok
    protected void onAddBookSelected(Book book) {
        try {
            booksDb.addBook(book);

            booksView.showAlertAndWait(
                    "Book added successfully.", INFORMATION);

        } catch (Exception e) {
            booksView.showAlertAndWait(
                    "Could not add book: " + e.getMessage(), ERROR);
        }
    }

    // C
    // Uppdaterar betyget på vald bok
    protected void onRateBookSelected(Book book, int rating) {

        if (book == null) {
            booksView.showAlertAndWait(
                    "Select a book first.", WARNING);
            return;
        }

        try {
            // Ändrar först betyget i databasen
            booksDb.updateRating(book.getIsbn(), rating);

            // Uppdaterar sedan bokobjektet
            book.setRating(rating);

            // Uppdaterar tabellen
            booksView.refreshTable();

            booksView.showAlertAndWait(
                    "Rating updated.", INFORMATION);

        } catch (Exception e) {
            booksView.showAlertAndWait(
                    "Could not update rating: " + e.getMessage(),
                    ERROR);
        }
    }

    // D
    // Visar information om bokens författare
    protected void onAuthorDetailsSelected(Book book) {

        if (book == null) {
            return;
        }

        try {
            List<Author> authors =
                    booksDb.getAuthorsByIsbn(book.getIsbn());

            StringBuilder details = new StringBuilder();

            // Samlar information om varje författare
            for (Author author : authors) {
                details.append("Name: ")
                        .append(author.getName())
                        .append("\n");

                details.append("Birth date: ")
                        .append(author.getBirthDate() == null
                                ? "Unknown"
                                : author.getBirthDate())
                        .append("\n\n");
            }

            if (authors.isEmpty()) {
                details.append("No authors found.");
            }

            // Visar författarinformation i ett Alert-fönster
            booksView.showAlertAndWait(
                    details.toString(), INFORMATION);

        } catch (Exception e) {
            booksView.showAlertAndWait(
                    e.getMessage(), ERROR);
        }
    }
}