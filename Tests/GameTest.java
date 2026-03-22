import static org.junit.jupiter.api.Assertions.*;

import Players.HumanPlayer;
import Players.Player;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import GameLogic.*;
public class GameTest {

        private CaptureGoGame game;
        private Player player1;
        private Player player2;

        @BeforeEach
        public void setUp() {
            game = new CaptureGoGame();
            player1 = new HumanPlayer("BlackPlayer" ,Stone.BLACK);
            player2 = new HumanPlayer("WhitePlayer", Stone.WHITE);
            game.setPlayer1(player1);
            game.setPlayer2(player2);
        }

        @Test
        public void testConstructor() {
            assertNotNull(game.getBoard());
            assertEquals(player1, game.getPlayer1());
            assertEquals(player2, game.getPlayer2());
        }

        @Test
        public void testSetGetPlayer1() {
            Player newPlayer = new HumanPlayer("WhitePlayer",Stone.BLACK);
            game.setPlayer1(newPlayer);
            assertEquals(newPlayer, game.getPlayer1());
        }

        @Test
        public void testSetGetPlayer2() {
            Player newPlayer = new HumanPlayer("WhitePlayer",Stone.WHITE);
            game.setPlayer2(newPlayer);
            assertEquals(newPlayer, game.getPlayer2());
        }

        @Test
        public void testSetGetBoard() {
            game = new CaptureGoGame();
            game.setPlayer1(player1);
            game.setPlayer2(player2);
            assertNotNull(game.getBoard());
        }

        @Test
        public void testIsGameover() {
            Board board = game.getBoard();
            board.setField(7, Stone.BLACK);
            board.setField(14, Stone.WHITE);
            board.setField(15,Stone.BLACK);
            board.setField(21, Stone.BLACK);
            assertTrue(game.isGameover());
        }

        @Test
        public void testGetTurn() {
            assertEquals(player1, game.getTurn());
            Intersection player1 = new Intersection(game.getTurn().getMark(), 3);
            game.doMove(player1);
            assertEquals(player2, game.getTurn());
        }

        @Test
        void gameOverConditionNoWinner() {
            int[] noWinnerMoves = {0, 1, 2, 20, 21, 30, 43, 11};
            Player currentPlayer = game.getPlayer1();

            for (int move : noWinnerMoves) {
                game.doMove(new Intersection(currentPlayer.getMark(), move));
                currentPlayer = game.getTurn();
            }
            assertFalse(game.isGameover());
            assertNull(game.getWinner());

        }
        @Test
        void gameOverConditionWinner(){
            int[] WinnerMoves = {0, 6, 5, 20, 13};
            Player currentPlayer = game.getPlayer1();

            for (int move : WinnerMoves) {
                game.doMove(new Intersection(currentPlayer.getMark(), move));
                currentPlayer = game.getTurn();
            }
            assertTrue(game.isGameover());
            assertEquals(game.getPlayer1(), game.getWinner());
        }

            @Test
            public void testGetValidMoves() {
                // Assuming board is initially empty, all positions should be valid
                List<Integer> validMoves = game.getValidMoves();
                assertEquals(game.getBoard().getTotalFields(), validMoves.size());
            }

            @Test
            public void testIsValidMove() {
                Intersection validMove = new Intersection(Stone.BLACK, 0);
                Intersection invalidMove = new Intersection(Stone.BLACK, 50);

                assertTrue(game.isValidMove(validMove));
                assertFalse(game.isValidMove(invalidMove));
            }

            @Test
            public void testDoMove() {
                //valid
                Intersection validMove = new Intersection(Stone.BLACK, 0);
                game.doMove(validMove);
                assertEquals(Stone.BLACK, game.getBoard().getField(0));  // Check if the move was made correctly

                //invalid move
                Intersection invalidMove = new Intersection(Stone.BLACK, 50);
                game.doMove(invalidMove);
                // Since the move is invalid, the board state should not change
                assertNotEquals(Stone.BLACK, game.getBoard().getField(50));
            }

            @Test
            void moveOnEdge() {
                game.doMove(new Intersection(game.getPlayer1().getMark(), 0)); // Top-left corner
                assertEquals(game.getPlayer1().getMark(), game.getBoard().getField(0));

                game.doMove(new Intersection(game.getPlayer2().getMark(), 6)); // Top-right corner
                assertEquals(game.getPlayer2().getMark(), game.getBoard().getField(6));

                game.doMove(new Intersection(game.getPlayer1().getMark(), 42)); // Bottom-left corner
                assertEquals(game.getPlayer1().getMark(), game.getBoard().getField(42));
            }

            @Test
            void fullGameSimulation() {
                int[] moves = {0, 1, 2, 20 ,43,29,41,36 ,23,24,25,6};
                Player currentPlayer = game.getPlayer1();

                for (int move : moves) {
                    game.doMove(new Intersection(currentPlayer.getMark(), move));
                    assertNotEquals(Stone.EMPTY, game.getBoard().getField(move));
                    assertEquals(currentPlayer.getMark(), game.getBoard().getField(move));
                    currentPlayer = game.getTurn();
                    assertFalse(game.isGameover());
                }
                //does a winning move
                game.doMove(new Intersection(currentPlayer.getMark() , 8));
                assertTrue(game.isGameover());
                assertNotNull(game.getWinner());
            }
            @Test
            void TestGameoverBoardFull(){
                int totalFields = game.getBoard().getTotalFields();
                Player currentPlayer = player1;

                for (int i = 0; i < totalFields; i++) {
                    Intersection move = new Intersection(currentPlayer.getMark(), i);
                    game.doMove(move);
                    currentPlayer = game.getTurn();
                }
                for (int i = 0; i < totalFields; i++) {
                    assertNotEquals(Stone.EMPTY, game.getBoard().getField(i), "All fields should be filled.");
                }
                assertTrue(game.isGameover(), "Game should be over when the board is full.");


                Intersection invalidMove = new Intersection(player1.getMark(), 0);
                assertFalse(game.isValidMove(invalidMove), "No more moves should be valid when the board is full.");

                // Determine and assert the winner
                Player winner = game.getWinner();
            }
            @Test
            void testRandomGame(){
                int totalFields = game.getBoard().getTotalFields();
                boolean isGameOver = false;

                // Keep track of all valid moves
                ArrayList<Integer> availableMoves = new ArrayList<>();
                for (int i = 0; i < totalFields; i++) {
                    availableMoves.add(i);
                }

                // Simulate the game by randomly selecting moves
                Player currentPlayer = player1;
                while (!availableMoves.isEmpty() && !isGameOver) {
                    // Randomly pick a move from the available moves
                    int randomIndex = (int) (Math.random() * availableMoves.size());
                    int move = availableMoves.get(randomIndex);

                    // Perform the move
                    Intersection randomMove = new Intersection(currentPlayer.getMark(), move);
                    game.doMove(randomMove);

                    // Assert the move was valid and applied correctly
                    assertEquals(currentPlayer.getMark(), game.getBoard().getField(move),
                                 "The move should be correctly applied to the board.");

                    // Remove the move from available moves
                    availableMoves.remove(randomIndex);

                    // Check game-over condition after each move
                    isGameOver = game.isGameover();

                    // If the game is over validate the winner
                    if (isGameOver) {
                        Player winner = game.getWinner();
                    }
                    currentPlayer = game.getTurn();
                }
                assertTrue(isGameOver, "The game should end when all valid moves are made or a winner is determined.");
            }

}




