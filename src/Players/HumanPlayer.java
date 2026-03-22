package Players;

import GameLogic.Game;
import GameLogic.Intersection;
import GameLogic.Stone;
import java.util.Scanner;

public class HumanPlayer extends Player {
    private final Scanner scanner;
    private Stone stone;
    /**
     * The constructor for player takes a name and a mark.
     *
     * @param name  The name of the player as a String.
     * @param stone stones color of the player as a Stone.
     */
    public HumanPlayer(String name, Stone stone) {
        super(name, stone);
        this.scanner = new Scanner(System.in);
        this.stone = stone;
    }

    @Override
    public Intersection determineMove(Game game) {
        while (true) {
            boolean flag1 = false;
            boolean flag2 = false;
            System.out.print(getName() + ", enter your move: ");
            String input = scanner.nextLine().trim();
            if (input.length() == 2) {
                flag1 = !Character.isDigit(input.charAt(0));
                flag2 = !Character.isDigit(input.charAt(1));
            }
            if (input.length() > 2 || flag1 || flag2 || input.isEmpty()) {
                System.out.println("Invalid input. Please select a number between 0 and 48: ");
                continue;
            }
            int pos = Integer.parseInt(input);
            Intersection intersection = new Intersection(this.stone, pos);
            if (game.isValidMove(intersection)) {
                return intersection;
            } else {
                System.out.println("Invalid move. The position is already occupied or does not exist on the board. " +
                                           "Try again.");
            }
        }
    }
}
