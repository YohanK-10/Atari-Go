package GameLogic;

import AI.EasyAI;
import AI.SmartAI;
import Players.AIPlayer;
import Players.HumanPlayer;
import Players.Player;
import java.util.Scanner;

/**
 * The CaptureGoTUI class provides a terminal-based user interface
 * for the game of Capture Go. It allows users to play the game against
 * either another human player or an easy-level AI opponent.
 * The game involves two players, each taking turns to make moves until
 * the game is over, and it provides a way to announce the winner.
 */
public class CaptureGoTUI {

    /**
     * The CaptureGoGame instance that handles the logic of the game.
     */
    public CaptureGoGame game;

    /**
     * Constructs a new CaptureGoTUI object and initializes the game.
     */
    public CaptureGoTUI() {
        this.game = new CaptureGoGame();
    }

    /**
     * The main entry point of the application.
     * It creates an instance of CaptureGoTUI and starts the gameplay.
     *
     * @param args the command-line arguments (not used)
     */
    public static void main(String[] args) {
        CaptureGoTUI instObject = new CaptureGoTUI();
        instObject.gamePlay();
    }

    /**
     * Initializes the game by setting up player names and types.
     * Prompts the users for their names and allows the option to play against an AI.
     * If a player enters "-Easy" or "-Smart", they will play against an AI opponent.
     * The first player is assigned the black stones and the second player
     * is assigned the white stones.
     */
    public void initialStart() {
        System.out.println("Welcome to Capture Go");
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter your name (player1) : ");
        String name1 = scanner.nextLine();
        if (name1.equals("-Smart")) {
            game.setPlayer1(new AIPlayer(name1, Stone.BLACK, new SmartAI()));
        } else if (name1.equals("-Easy")) {
            game.setPlayer1(new AIPlayer(name1, Stone.BLACK, new EasyAI()));
        } else {
            game.setPlayer1(new HumanPlayer(name1, Stone.BLACK));
        }

        System.out.println("Enter your name (player2) : ");
        String name2 = scanner.nextLine();
        if (name2.equals("-Smart")) {
            game.setPlayer2(new AIPlayer(name2, Stone.WHITE, new SmartAI()));
        } else if (name2.equals("-Easy")) {
            game.setPlayer2(new AIPlayer(name2, Stone.WHITE, new EasyAI()));
        } else {
            game.setPlayer2(new HumanPlayer(name2, Stone.WHITE));
        }
    }

    /**
     * Controls the flow of the game. Alternates turns between the players until
     * the game is over. Displays the game board after each move.
     * When the game ends, it calls "gamestatus()" to display the result.
     */
    public void gamePlay() {
        initialStart();
        while (!game.isGameover()) {
            System.out.println(game.getBoard().toString());
            if (game.getTurn() == game.getPlayer1()) {
                game.doMove(game.getPlayer1().determineMove(game));
            } else {
                game.doMove(game.getPlayer2().determineMove(game));
            }
        }
        System.out.println(game.getBoard().toString());
        gamestatus();
    }

    /**
     * Displays the game result. It checks if the game is over and announces the winner.
     * If the winner is not null, it prints the winner's name and mark. If something
     * goes wrong and no winner can be determined, it displays an error message.
     */
    public void gamestatus() {
        if (game.isGameover()) {
            Player winner = game.getWinner();
            if (winner != null) {
                System.out.println(winner + " wins! " + winner.getMark());
            } else {
                System.out.println("Something is wrong");
            }
        }
    }
}
