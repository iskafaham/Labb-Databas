package se.kth.anderslm.booksdb.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import se.kth.anderslm.booksdb.model.Book;
import se.kth.anderslm.booksdb.model.Author;
import se.kth.anderslm.booksdb.model.Genre;
import se.kth.anderslm.booksdb.model.IBooksDb;
import se.kth.anderslm.booksdb.model.SearchMode;

import java.util.List;

/**
 * Hanterar applikationens användargränssnitt.
 * Ursprunglig implementation av anderslm@kth.se.
 */
public class BooksView extends VBox {

    private TableView<Book> booksTable;
    private ObservableList<Book> booksInTable;

    private ComboBox<SearchMode> searchModeBox;
    private TextField searchField;
    private Button searchButton;

    private MenuBar menuBar;

    // Skapar kontrollern och initierar vyn
    public BooksView(IBooksDb booksDb) {
        final Controller controller = new Controller(booksDb, this);
        this.init(controller);
    }

    // Visar böcker i tabellen
    public void displayBooks(List<Book> books) {
        booksInTable.clear();
        booksInTable.addAll(books);
    }

    // Visar information eller felmeddelanden
    protected void showAlertAndWait(String msg, Alert.AlertType type) {
        Alert alert = new Alert(type, msg);
        alert.showAndWait();
    }

    // Uppdaterar tabellens innehåll
    protected void refreshTable() {
        booksTable.refresh();
    }

    // Initierar användargränssnittets delar
    void init(Controller controller) {

        booksInTable = FXCollections.observableArrayList();

        initBooksTable(controller);
        initSearchView(controller);
        initMenus(controller);

        FlowPane bottomPane = new FlowPane();
        bottomPane.setHgap(10);
        bottomPane.setPadding(new Insets(10, 10, 10, 10));

        bottomPane.getChildren().addAll(
                searchModeBox, searchField, searchButton);

        BorderPane mainPane = new BorderPane();
        mainPane.setCenter(booksTable);
        mainPane.setBottom(bottomPane);
        mainPane.setPadding(new Insets(10, 10, 10, 10));

        this.getChildren().addAll(menuBar, mainPane);

        VBox.setVgrow(mainPane, Priority.ALWAYS);
    }

    // Skapar tabellen och dess kolumner
    private void initBooksTable(Controller controller) {

        booksTable = new TableView<>();
        booksTable.setEditable(false);

        booksTable.setPlaceholder(
                new Label("No rows to display"));

        // Skapar kolumner för bokens information
        TableColumn<Book, String> titleCol =
                new TableColumn<>("Title");

        TableColumn<Book, String> isbnCol =
                new TableColumn<>("ISBN");

        TableColumn<Book, Integer> yearCol =
                new TableColumn<>("Publication year");

        TableColumn<Book, String> publisherCol =
                new TableColumn<>("Publisher");

        TableColumn<Book, Integer> ratingCol =
                new TableColumn<>("Rating");

        booksTable.getColumns().addAll(
                titleCol, isbnCol, yearCol,
                publisherCol, ratingCol);

        // Anger kolumnernas bredd
        titleCol.setPrefWidth(200);
        isbnCol.setPrefWidth(130);
        yearCol.setPrefWidth(110);
        publisherCol.setPrefWidth(150);
        ratingCol.setPrefWidth(70);

        // Hämtar värden från Book-objektets getters
        titleCol.setCellValueFactory(
                new PropertyValueFactory<>("title"));

        isbnCol.setCellValueFactory(
                new PropertyValueFactory<>("isbn"));

        yearCol.setCellValueFactory(
                new PropertyValueFactory<>("publicationYear"));

        publisherCol.setCellValueFactory(
                new PropertyValueFactory<>("publisher"));

        ratingCol.setCellValueFactory(
                new PropertyValueFactory<>("rating"));

        // Kopplar tabellen till listan med böcker
        booksTable.setItems(booksInTable);

        // Visar författarinformation när en bok väljs
        booksTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldBook, newBook) -> {

                    if (newBook != null) {
                        controller.onAuthorDetailsSelected(newBook);
                    }
                });
    }

    // Skapar sökfält och sökalternativ
    private void initSearchView(Controller controller) {

        searchField = new TextField();
        searchField.setPromptText("Search for...");

        searchModeBox = new ComboBox<>();

        // Hämtar alla sökalternativ från SearchMode
        searchModeBox.getItems().addAll(SearchMode.values());

        searchModeBox.setValue(SearchMode.Title);

        searchButton = new Button("Search");

        // Skickar sökningen vidare till kontrollern
        EventHandler<ActionEvent> searchHandler = (event) -> {

            String searchFor = searchField.getText();
            SearchMode mode = searchModeBox.getValue();

            controller.onSearchSelected(searchFor, mode);
        };

        // Sökning via knappen eller Enter
        searchButton.setOnAction(searchHandler);
        searchField.setOnAction(searchHandler);
    }

    // Skapar menyer och kopplar deras händelser
    private void initMenus(Controller controller) {

        Menu fileMenu = new Menu("File");

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(
                event -> controller.onExitSelected());

        MenuItem connectItem = new MenuItem("Connect to Db");
        connectItem.setOnAction(
                event -> controller.onConnectSelected());

        MenuItem disconnectItem = new MenuItem("Disconnect");
        disconnectItem.setOnAction(
                event -> controller.onDisconnectSelected());

        fileMenu.getItems().addAll(
                exitItem, connectItem, disconnectItem);

        Menu searchMenu = new Menu("Search");

        MenuItem titleItem = new MenuItem("Title");
        MenuItem isbnItem = new MenuItem("ISBN");
        MenuItem authorItem = new MenuItem("Author");
        MenuItem ratingItem = new MenuItem("Rating");
        MenuItem genreItem = new MenuItem("Genre");

        // Ändrar valt sökalternativ
        titleItem.setOnAction(
                event -> searchModeBox.setValue(SearchMode.Title));

        isbnItem.setOnAction(
                event -> searchModeBox.setValue(SearchMode.ISBN));

        authorItem.setOnAction(
                event -> searchModeBox.setValue(SearchMode.Author));

        ratingItem.setOnAction(
                event -> searchModeBox.setValue(SearchMode.Rating));

        genreItem.setOnAction(
                event -> searchModeBox.setValue(SearchMode.Genre));

        searchMenu.getItems().addAll(
                titleItem, isbnItem, authorItem,
                ratingItem, genreItem);

        Menu manageMenu = new Menu("Manage");

        MenuItem addItem = new MenuItem("Add book");
        addItem.setOnAction(
                event -> showAddBookDialog(controller));


        MenuItem rateItem = new MenuItem("Rate book");
        rateItem.setOnAction(
                event -> showRatingDialog(controller));

        manageMenu.getItems().addAll(addItem, rateItem);

        menuBar = new MenuBar();

        menuBar.getMenus().addAll(
                fileMenu, searchMenu, manageMenu);
    }

    // Visar ett dialogfönster för att lägga till en bok
    private void showAddBookDialog(Controller controller) {

        try {

            // Hämtar befintliga författare och genrer
            List<Author> authors = controller.getAllAuthors();
            List<Genre> genres = controller.getAllGenres();

            Dialog<Book> dialog = new Dialog<>();
            dialog.setTitle("Add book");
            dialog.setHeaderText("Enter book information");

            ButtonType addButton = new ButtonType(
                    "Add", ButtonBar.ButtonData.OK_DONE);

            dialog.getDialogPane().getButtonTypes().addAll(
                    addButton, ButtonType.CANCEL);

            // Skapar inmatningsfält
            TextField isbnField = new TextField();
            TextField titleField = new TextField();
            TextField yearField = new TextField();
            TextField publisherField = new TextField();

            // Visar befintliga författare
            ListView<Author> authorList = new ListView<>(
                    FXCollections.observableArrayList(authors));

            // Tillåter flera författare
            authorList.getSelectionModel().setSelectionMode(
                    SelectionMode.MULTIPLE);

            authorList.setPrefHeight(100);

            // Visar befintliga genrer
            ListView<Genre> genreList = new ListView<>(
                    FXCollections.observableArrayList(genres));

            // Tillåter flera genrer
            genreList.getSelectionModel().setSelectionMode(
                    SelectionMode.MULTIPLE);

            genreList.setPrefHeight(100);

            // Placerar fälten i dialogfönstret
            GridPane grid = new GridPane();

            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));

            grid.add(new Label("ISBN:"), 0, 0);
            grid.add(isbnField, 1, 0);

            grid.add(new Label("Title:"), 0, 1);
            grid.add(titleField, 1, 1);

            grid.add(new Label("Publication year:"), 0, 2);
            grid.add(yearField, 1, 2);

            grid.add(new Label("Publisher:"), 0, 3);
            grid.add(publisherField, 1, 3);

            grid.add(new Label("Authors:"), 0, 4);
            grid.add(authorList, 1, 4);

            grid.add(new Label("Genres:"), 0, 5);
            grid.add(genreList, 1, 5);

            dialog.getDialogPane().setContent(grid);

            // Kontrollerar informationen innan dialogen stängs
            dialog.getDialogPane()
                    .lookupButton(addButton)
                    .addEventFilter(ActionEvent.ACTION, event -> {

                        if (isbnField.getText().isBlank()
                                || titleField.getText().isBlank()
                                || yearField.getText().isBlank()
                                || publisherField.getText().isBlank()) {

                            showAlertAndWait(
                                    "Fill in all fields.",
                                    Alert.AlertType.WARNING);

                            event.consume();
                            return;
                        }

                        // Kontrollerar att året är ett heltal
                        try {
                            Integer.parseInt(
                                    yearField.getText().trim());

                        } catch (NumberFormatException e) {

                            showAlertAndWait(
                                    "Enter a valid publication year.",
                                    Alert.AlertType.WARNING);

                            event.consume();
                            return;
                        }

                        // Kontrollerar att författare och genre valts
                        if (authorList.getSelectionModel()
                                .getSelectedItems().isEmpty()
                                || genreList.getSelectionModel()
                                .getSelectedItems().isEmpty()) {

                            showAlertAndWait(
                                    "Select at least one author and genre.",
                                    Alert.AlertType.WARNING);

                            event.consume();
                        }
                    });

            // Skapar ett Book-objekt från inmatningen
            dialog.setResultConverter(button -> {

                if (button != addButton) {
                    return null;
                }

                Book book = new Book(
                        isbnField.getText().trim(),
                        titleField.getText().trim(),
                        Integer.parseInt(yearField.getText().trim()),
                        publisherField.getText().trim(),
                        null
                );

                // Lägger till valda författare
                for (Author author : authorList.getSelectionModel()
                        .getSelectedItems()) {

                    book.addAuthor(author);
                }

                // Lägger till valda genrer
                for (Genre genre : genreList.getSelectionModel()
                        .getSelectedItems()) {

                    book.addGenre(genre);
                }

                return book;
            });

            // Skickar den nya boken till kontrollern
            dialog.showAndWait().ifPresent(
                    controller::onAddBookSelected);

        } catch (Exception e) {

            showAlertAndWait(
                    e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Visar ett dialogfönster för betygssättning
    private void showRatingDialog(Controller controller) {

        // Hämtar vald bok från tabellen
        Book book = booksTable.getSelectionModel()
                .getSelectedItem();

        // Kontrollerar att en bok har valts
        if (book == null) {

            showAlertAndWait(
                    "Select a book first.",
                    Alert.AlertType.WARNING);

            return;
        }

        // Skapar en dialog med betyg mellan 1 och 5
        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(
                3, List.of(1, 2, 3, 4, 5));

        dialog.setTitle("Rate book");
        dialog.setHeaderText(book.getTitle());
        dialog.setContentText("Select rating:");

        // Skickar valt betyg till kontrollern
        dialog.showAndWait().ifPresent(
                rating -> controller.onRateBookSelected(book, rating));
    }
}