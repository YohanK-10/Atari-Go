package Players;
import GameLogic.Game;
import GameLogic.Intersection;
import GameLogic.Stone;

/**
 * Player is the abstract class for every class that wants to interact with the game.
 * Player has a mark and a name and a list that contains that boxes/points it has.
 * It also has getters for the mark and name and boxes, and it has adders for the boxes.
 * One of the important methods of player is determineMove() which decides on a move and returns it.
 */
public abstract class Player {
    private final String name;
    private final Stone stone;

    /**
     * The constructor for player takes a name and a mark and makes a player with those fields.
     * @param name The name of the player as a String.
     * @param stone stones color of the player as a Stone.
     */
    public Player(String name, Stone stone) {
        this.name = name;
        this.stone = stone;
    }

    /**
     * The getter for the name belonging to the player.
     * @return The name of this player as a String.
     */
    public String getName() {
        return name;
    }

    /**
     * The getter for the mark belonging to this player.
     * @return the mark of this player as a Mark.
     */
    public Stone getMark() {
        return stone;
    }

    /**
     * This is the method the subclasses of this abstract class will use to make their move.
     * After a move is made this method will return the made move.
     * @param game The game is the input so that the player using this method has access to this game.
     * @return The move that was made as an intersection
     */
    public abstract Intersection determineMove(Game game);

    /**
     * The toString() method for this player, can be called to get this players name.
     * @return The player name.
     */
    public String toString() {
        return ("Player: " + name);
    }
}

