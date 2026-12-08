package se.kth.anderslm.booksdb.model;

/**
 * Representerar en genre.
 */
public class Genre {

    private final int genreID;
    private final String name;

    public Genre(int genreID, String name) {
        this.genreID = genreID;
        this.name = name;
    }

    public int getGenreID() {
        return genreID;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}