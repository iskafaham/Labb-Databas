package se.kth.anderslm.booksdb;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.kth.anderslm.booksdb.model.IBooksDb;
import se.kth.anderslm.booksdb.model.BooksDbPostgreSQLImpl;
import se.kth.anderslm.booksdb.view.BooksView;

import java.io.IOException;

public class Main extends Application {

    // Startar applikationen
    @Override
    public void start(Stage primaryStage) throws IOException {

        // Skapar modellen med vår riktiga databas
        IBooksDb booksDb = new BooksDbPostgreSQLImpl(
                "books_app", "abbemohamed05");

        // Ansluter till databasen
        booksDb.connect();

        // Skapar vyn som även skapar kontrollern
        BooksView booksView = new BooksView(booksDb);

        // Skapar applikationens fönster
        Scene scene = new Scene(booksView, 800, 600);
        primaryStage.setTitle("Books Database Client");

        // Stänger databasanslutningen när fönstret stängs
        primaryStage.setOnCloseRequest(event -> {
            try {
                booksDb.disconnect();
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Startar JavaFX
    public static void main(String[] args) {
        launch();
    }
}