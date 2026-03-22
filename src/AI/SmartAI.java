package AI;

import GameLogic.*;
import Players.Player;
import Players.Strategy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SmartAI extends EasyAI {

    public Intersection determineMove(Game game) {
        if (game instanceof CaptureGoGame captureGoGame) {
            Stone aiColor = captureGoGame.getTurn().getMark();
            Stone opponentColor = (aiColor == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;

            // Find a winning move for the AI
            int winningMove = findWinningMove(captureGoGame.getBoard(), aiColor);
            if (winningMove != -1) {
                System.out.println("AI chooses a winning move.");
                return new Intersection(aiColor, winningMove);
            }

            // Find a blocking move to prevent the opponent from winning
            int blockingMove = findBlockingMove(captureGoGame.getBoard(), opponentColor);
            if (blockingMove != -1) {
                System.out.println("AI chooses to block the opponent.");
                return new Intersection(aiColor, blockingMove);
            }

            // If no winning or blocking move is found, fall back to random move
            System.out.println("AI chooses a random move.");
            return super.determineMove(game);
        }

        System.out.println("Default random move.");
        return super.determineMove(game);
    }
    private int findWinningMove(Board board, Stone aiColor) {
        // Mark safe stones on the board
        Map<Integer, Stone> safeStones = new HashMap<>();
        board.markSafeStones(safeStones);

        // Identify unsafe stones on the board
        Map<Integer, Stone> unsafeStones = board.unsafeStones(safeStones);

        // Loop through all possible moves
        for (int x = 0; x < board.DIM; x++) {
            for (int y = 0; y < board.DIM; y++) {
                int index = board.coordinatesToIndex(x, y);

                // Check if the current field is empty
                if (board.getField(index) == Stone.EMPTY) {
                    // Simulate a move by the AI
                    Board simulatedBoard = board.deepCopy(board);
                    simulatedBoard.setField(index, aiColor);

                    // Recalculate safe and unsafe stones for the simulated board
                    Map<Integer, Stone> simulatedSafeStones = new HashMap<>();
                    simulatedBoard.markSafeStones(simulatedSafeStones);
                    Map<Integer, Stone> simulatedUnsafeStones = simulatedBoard.unsafeStones(simulatedSafeStones);

                    // Check if this move captures any opponent stones
                    for (Map.Entry<Integer, Stone> entry : simulatedUnsafeStones.entrySet()) {
                        if (entry.getValue() != aiColor && simulatedBoard.isCaptured(entry.getKey(), simulatedUnsafeStones)) {
                            return index; // Winning move found
                        }
                    }
                }
            }
        }

        // No winning move found
        return -1;
    }
    private int findBlockingMove(Board board, Stone opponentColor) {
        //Mark safe stones on the board
        Map<Integer, Stone> safeStones = new HashMap<>();
        board.markSafeStones(safeStones);

        // Identify unsafe stones on the board
        Map<Integer, Stone> unsafeStones = board.unsafeStones(safeStones);

        //Loop through all possible moves
        for (int x = 0; x < board.DIM; x++) {
            for (int y = 0; y < board.DIM; y++) {
                int index = board.coordinatesToIndex(x, y);

                // Check if the current field is empty
                if (board.getField(index) == Stone.EMPTY) {
                    // Simulate the opponent's move
                    Board simulatedBoard = board.deepCopy(board);
                    simulatedBoard.setField(index, opponentColor);

                    // Recalculate safe and unsafe stones for the simulated board
                    Map<Integer, Stone> simulatedSafeStones = new HashMap<>();
                    simulatedBoard.markSafeStones(simulatedSafeStones);
                    Map<Integer, Stone> simulatedUnsafeStones = simulatedBoard.unsafeStones(simulatedSafeStones);

                    // Check if this move lets the opponent capture any of AI's stones
                    for (Map.Entry<Integer, Stone> entry : simulatedUnsafeStones.entrySet()) {
                        if (entry.getValue() != opponentColor && simulatedBoard.isCaptured(entry.getKey(), simulatedUnsafeStones)) {
                            return index; // Blocking move found
                        }
                    }
                }
            }
        }

        // No blocking move found
        return -1;
    }
}
