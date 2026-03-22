package Players;

import GameLogic.Game;
import GameLogic.Intersection;

public interface Strategy {
    public Intersection determineMove(Game game);
}
