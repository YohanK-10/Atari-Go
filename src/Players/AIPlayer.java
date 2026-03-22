package Players;

import GameLogic.Game;
import GameLogic.Intersection;
import GameLogic.Intersection;
import GameLogic.Stone;

public class AIPlayer extends Player {
    private Strategy strategy;
    /**
     * The constructor for player takes a name and a mark and makes a new set of boxes.
     * @param name  The name of the player as a String.
     * @param stone stones color of the player as a Stone.
     */
    public AIPlayer(String name, Stone stone, Strategy strategy) {
        super(name, stone);
        this.strategy = strategy;
    }

    @Override
    public Intersection determineMove(Game game) {
        return strategy.determineMove(game);
    }
}
