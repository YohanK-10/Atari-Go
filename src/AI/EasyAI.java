package AI;
import GameLogic.Game;
import GameLogic.Intersection;
import GameLogic.Stone;
import Players.Player;
import Players.Strategy;
import java.util.List;
import java.util.Random;

public class EasyAI implements Strategy {
    Random random = new Random();

    @Override
    public Intersection determineMove(Game game) {
        List<Integer> validMovesList = game.getValidMoves();
        int randomnNumber = random.nextInt(49);
        while (!validMovesList.contains(randomnNumber)){
            randomnNumber = random.nextInt(49);
        }
        return new Intersection(game.getTurn().getMark(), randomnNumber);
    }
}
