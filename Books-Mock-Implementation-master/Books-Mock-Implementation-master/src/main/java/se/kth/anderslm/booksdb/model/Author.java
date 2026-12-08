package se.kth.anderslm.booksdb.model;

import java.time.LocalDate;

/**
 * Representerar en författare.
 */
public class Author {

    private final int authorID;
    private final String name;
    private final LocalDate birthDate;

    public Author(int authorID, String name, LocalDate birthDate) {
        this.authorID = authorID;
        this.name = name;
        this.birthDate = birthDate;
    }

    public int getAuthorID() {
        return authorID;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public String toString() {
        return name;
    }
}