package GameLogic;

/**
 * The Intersction class represents a single intersection (or field) on the game board.
 * It stores information about the stone present at the intersection and its location on the board.
 */
public class Intersection {
    /**
     * The stone present at this intersection.
     */
    private Stone stone;

    /**
     * The location of this intersection on the board.
     * This is a unique identifier for the intersection.
     */
    private final int location;

    /**
     * Constructs an Intersection object with the specified stone and location.
     *
     * @param stone    the Stone at this intersection.
     * @param location the unique index representing the location of this intersection.
     */
    public Intersection(Stone stone, int location) {
        this.location = location;
        this.stone = stone;
    }

    /**
     * Retrieves the stone present at this intersection.
     *
     * @return the Stone at this intersection.
     */
    public Stone getMark() {
        return stone;
    }

    /**
     * Sets the stone at this intersection.
     *
     * @param stone the  Stone to place at this intersection.
     */
    public void setMark(Stone stone) {
        this.stone = stone;
    }

    /**
     * Retrieves the location of this intersection on the board.
     *
     * @return the location of this intersection as an integer index.
     */
    public int getLocation() {
        return location;
    }

    /**
     * Returns a symbol representing the stone at this intersection.
     * The symbol is "BB" for a black stone and "WW" for a white stone.
     *
     * @param stone the Stone for which the symbol is to be retrieved.
     * @return a string representation of the stone's symbol.
     */
    public String symbol(Stone stone) {
        if (stone == Stone.BLACK) {
            return "BB";
        } else {
            return "WW";
        }
    }
}
