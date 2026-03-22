package GameLogic;
import Players.Player;
import java.util.List;
/**
 * A simple turn-based game.
 */
public interface Game {
    //@ instance invariant !isGameover() ==> getValidMoves().size() > 0;
    //@ instance invariant !isGameover() ==> getWinner() == null;
    //@ instance invariant !isGameover() ==> getTurn() != null;

    /**
     * Check if the game is over.
     * @return whether the game is over
     */
    //@ pure;
    boolean isGameover();

    /**
     * Query whose turn it is.
     * @return the player whose turn it is.
     */
    //@ pure;
    Player getTurn();

    /**
     * Get the winner of the game.
     * @return the winner, or null if the game is not over
     */
    //@ pure;
    Player getWinner();

    /**
     * Return all moves that are valid in the current state of the game.
     * @return the list of currently valid moves.
     */
    List<Integer> getValidMoves();

    /**
     * Check if a move is a valid move.
     * @param intersection the index to check.
     * @return true if the move is a valid move.
     */
    boolean isValidMove(Intersection intersection);

    /**
     * Perform the move, assuming it is a valid move.
     * @param intersection the move to play
     */
    void doMove(Intersection intersection);
}

